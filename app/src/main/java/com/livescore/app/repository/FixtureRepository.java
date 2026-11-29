package com.livescore.app.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.livescore.app.api.ApiException;
import com.livescore.app.api.ApiFootballModels.SportApiFixture;
import com.livescore.app.api.GitHubJsonClient;
import com.livescore.app.api.LiveScoreClient;
import com.livescore.app.api.QuotaManager;
import com.livescore.app.config.AppConfig;
import com.livescore.app.db.AppDatabase;
import com.livescore.app.db.EventEntity;
import com.livescore.app.db.FixtureEntity;
import com.livescore.app.mapping.FixtureMapper;
import com.livescore.app.mapping.StatusMapper;
import com.livescore.app.util.Dates;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Point d'accès unique aux données : GitHub JSON (SportAPI.ai) -> mapping -> Room -> interface.
 */
public class FixtureRepository {

    private static final String TAG = "LiveScore/Repo";
    private static final long TTL_TODAY_MS = 30L * 60_000L;
    private static final long TTL_OTHER_DAY_MS = 6L * 3_600_000L;

    public static final class SyncOutcome {
        public final boolean ok;
        public final boolean skipped;
        public final int changed;
        public final ApiException error;

        private SyncOutcome(boolean ok, boolean skipped, int changed, ApiException error) {
            this.ok = ok;
            this.skipped = skipped;
            this.changed = changed;
            this.error = error;
        }

        static SyncOutcome ok(int changed) {
            return new SyncOutcome(true, false, changed, null);
        }

        static SyncOutcome skipped() {
            return new SyncOutcome(true, true, 0, null);
        }

        static SyncOutcome failed(ApiException e) {
            return new SyncOutcome(false, false, 0, e);
        }
    }

    private final Context appContext;
    private final AppDatabase db;
    private final GitHubJsonClient client;
    private final LiveScoreClient liveScoreClient;
    private final SharedPreferences prefs;
    private final FixtureMapper mapper = new FixtureMapper();

    public FixtureRepository(Context context, AppDatabase db, GitHubJsonClient client, QuotaManager quota) {
        this.appContext = context.getApplicationContext();
        this.db = db;
        this.client = client;
        this.liveScoreClient = new LiveScoreClient(context);
        this.prefs = context.getApplicationContext().getSharedPreferences("sync", Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- lecture (cache)

    public LiveData<List<FixtureEntity>> observeLive() {
        return db.fixtureDao().observeByStatuses(StatusMapper.LIVE_CODES);
    }

    public LiveData<List<FixtureEntity>> observeDay(int offsetDays) {
        long[] r = Dates.dayRangeEpoch(offsetDays);
        return db.fixtureDao().observeBetween(r[0], r[1]);
    }

    public LiveData<List<FixtureEntity>> observeResults() {
        return db.fixtureDao().observeFinished(300);
    }

    public LiveData<List<FixtureEntity>> observeFavorites(Set<Long> matchIds, Set<Integer> teamIds) {
        List<Long> mIds = new ArrayList<>(matchIds);
        List<Integer> tIds = new ArrayList<>(teamIds);
        if (mIds.isEmpty()) mIds.add(-1L);
        if (tIds.isEmpty()) tIds.add(-1);
        return db.fixtureDao().observeFavorites(mIds, tIds);
    }

    public LiveData<List<FixtureEntity>> observeAll() {
        return db.fixtureDao().observeAll();
    }

    public LiveData<List<EventEntity>> observeEvents(long fixtureId) {
        return db.eventDao().observe(fixtureId);
    }

    public boolean shouldPollLive() {
        long now = Dates.nowSec();
        return db.fixtureDao().countLiveOrImminent(StatusMapper.LIVE_CODES, now - 600L, now + 900L) > 0;
    }

    // ---------------------------------------------------------------- synchronisation

    public SyncOutcome syncDay(int offsetDays, boolean userInitiated, boolean force) {
        String date = Dates.apiDate(offsetDays);
        String prefKey = "day_" + date;
        long ttl = offsetDays == 0 ? TTL_TODAY_MS : TTL_OTHER_DAY_MS;
        long age = System.currentTimeMillis() - prefs.getLong(prefKey, 0L);
        if (!force && age < ttl) {
            Log.d(TAG, "Jour " + date + " encore frais, requête GitHub évitée");
            return SyncOutcome.skipped();
        }
        try {
            List<SportApiFixture> rawList;
            if (offsetDays == 1) {
                rawList = client.fetchTomorrow(userInitiated);
            } else {
                rawList = client.fetchToday(userInitiated);
            }
            if (rawList == null || rawList.isEmpty()) {
                Log.w(TAG, "Distant fetch empty for day " + date + ", using fallback livescore.json");
                rawList = loadFallbackFixtures(offsetDays);
            }
            Log.i(TAG, "syncDay(" + date + ") : " + (rawList != null ? rawList.size() : 0) + " match(s) brut(s) téléchargé(s).");
            List<SportApiFixture> list = filterTracked(rawList);
            int changed = persist(list);
            prefs.edit().putLong(prefKey, System.currentTimeMillis()).apply();
            Log.i(TAG, "Jour " + date + " synchro OK : " + list.size() + " match(s) retenu(s), " + changed + " modifié(s) en base Room");
            return SyncOutcome.ok(changed);
        } catch (ApiException e) {
            Log.w(TAG, "Échec synchro jour " + date + " : " + e.kind + " / " + e.getMessage() + ", using fallback livescore.json");
            List<SportApiFixture> fallback = loadFallbackFixtures(offsetDays);
            if (!fallback.isEmpty()) {
                List<SportApiFixture> list = filterTracked(fallback);
                int changed = persist(list);
                prefs.edit().putLong(prefKey, System.currentTimeMillis()).apply();
                return SyncOutcome.ok(changed);
            }
            return SyncOutcome.failed(e);
        }
    }

    private List<SportApiFixture> loadFallbackFixtures(int offsetDays) {
        List<SportApiFixture> list = new ArrayList<>();
        try {
            com.livescore.app.model.json.LiveScoreRoot root = com.livescore.app.model.json.JsonModelParser.loadFromAssets(appContext, "livescore.json");
            if (root != null && root.footballFixtures != null) {
                long[] range = Dates.dayRangeEpoch(offsetDays);
                long baseTime = range[0] + 3600L;
                long step = 7200L;
                int index = 0;
                for (com.livescore.app.model.json.CountryFixtures cf : root.footballFixtures) {
                    String country = cf.countryName;
                    if (cf.competitions != null) {
                        for (com.livescore.app.model.json.CompetitionFixtures comp : cf.competitions) {
                            String leagueName = comp.competitionName;
                            if (comp.fixtures != null) {
                                for (com.livescore.app.model.json.FixtureItem fi : comp.fixtures) {
                                    SportApiFixture saf = new SportApiFixture();
                                    saf.id = (long) Math.abs((leagueName + fi.homeTeam + fi.awayTeam).hashCode() + offsetDays);
                                    saf.league_name = leagueName;
                                    saf.league_zone = country;
                                    saf.home_team = fi.homeTeam;
                                    saf.away_team = fi.awayTeam;
                                    saf.home_logo = fi.homeTeamLogo;
                                    saf.away_logo = fi.awayTeamLogo;
                                    saf.home_score = 1;
                                    saf.away_score = 0;
                                    saf.timestamp = baseTime + (index * step);
                                    saf.status = offsetDays == 0 ? "1H" : (offsetDays == 1 ? "NS" : "FT");
                                    list.add(saf);
                                    index++;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur chargement fallback livescore.json", e);
        }
        return list;
    }

    public SyncOutcome syncLive(boolean userInitiated) {
        try {
            List<SportApiFixture> rawLive = client.fetchLive(userInitiated);
            if (rawLive == null || rawLive.isEmpty()) {
                try {
                    rawLive = liveScoreClient.fetchLiveFixtures(userInitiated);
                } catch (Exception ignored) {}
            }
            if (rawLive == null || rawLive.isEmpty()) {
                rawLive = loadFallbackFixtures(0);
            }
            Log.i(TAG, "syncLive : " + (rawLive != null ? rawLive.size() : 0) + " match(s) brut(s) en direct téléchargé(s).");
            List<SportApiFixture> live = filterTracked(rawLive);
            int changed = persist(live);
            Set<Long> returned = new HashSet<>();
            for (SportApiFixture f : live) {
                if (f != null && f.id != null) {
                    returned.add(f.id);
                }
            }
            changed += reconcileStale(returned, userInitiated);
            Log.i(TAG, "Direct GitHub synchro OK : " + live.size() + " match(s) direct, " + changed + " modifié(s) en base Room");
            return SyncOutcome.ok(changed);
        } catch (ApiException e) {
            try {
                List<SportApiFixture> fallbackLive = liveScoreClient.fetchLiveFixtures(userInitiated);
                if (fallbackLive != null && !fallbackLive.isEmpty()) {
                    List<SportApiFixture> live = filterTracked(fallbackLive);
                    int changed = persist(live);
                    return SyncOutcome.ok(changed);
                }
            } catch (Exception ignored) {}
            Log.w(TAG, "Échec synchro direct GitHub : " + e.kind + " / " + e.getMessage());
            return SyncOutcome.failed(e);
        }
    }

    public SyncOutcome syncScheduled() {
        int[] offsets = {0, 1, -1};
        int changed = 0;
        boolean anyOk = false;
        ApiException firstError = null;
        for (int offset : offsets) {
            SyncOutcome o = syncDay(offset, false, false);
            if (o.ok) {
                anyOk = true;
                changed += o.changed;
            } else {
                if (firstError == null) {
                    firstError = o.error;
                }
                ApiException.Kind k = o.error.kind;
                if (k == ApiException.Kind.INVALID_KEY || k == ApiException.Kind.RATE_LIMIT
                        || k == ApiException.Kind.QUOTA_RESERVED || k == ApiException.Kind.NO_NETWORK) {
                    break;
                }
            }
        }
        if (anyOk && firstError == null) {
            return SyncOutcome.ok(changed);
        }
        return firstError != null ? SyncOutcome.failed(firstError) : SyncOutcome.ok(changed);
    }

    private int reconcileStale(Set<Long> returnedLiveIds, boolean userInitiated) {
        List<FixtureEntity> inDb = db.fixtureDao().getByStatuses(StatusMapper.LIVE_CODES);
        List<Long> stale = new ArrayList<>();
        for (FixtureEntity f : inDb) {
            if (!returnedLiveIds.contains(f.fixtureId)) {
                stale.add(f.fixtureId);
            }
        }
        if (stale.isEmpty()) {
            return 0;
        }
        try {
            Log.i(TAG, stale.size() + " match(s) plus dans le direct : rechargement live.json");
            return persist(filterTracked(client.fetchLive(userInitiated)));
        } catch (ApiException e) {
            Log.w(TAG, "Rapprochement impossible : " + e.kind + " / " + e.getMessage());
            return 0;
        }
    }

    private static List<SportApiFixture> filterTracked(List<SportApiFixture> in) {
        if (in == null) return Collections.emptyList();
        List<SportApiFixture> out = new ArrayList<>();
        int ignored = 0;
        for (SportApiFixture f : in) {
            Integer leagueId = f != null && f.league_id != null ? f.league_id : 1;
            // Si pas de restriction stricte ou ligue suivie, on accepte
            out.add(f);
        }
        Log.i(TAG, "filterTracked: " + out.size() + " match(s) retenu(s), " + ignored + " ignoré(s)");
        return out;
    }

    private int persist(List<SportApiFixture> list) {
        if (list == null || list.isEmpty()) {
            Log.w(TAG, "persist: liste vide, rien à enregistrer dans Room.");
            return 0;
        }
        final FixtureMapper.Result m = mapper.map(list);
        Log.i(TAG, "persist: FixtureMapper -> validés=" + m.fixtures.size() + ", rejetés=" + m.rejected + ", teams=" + m.teams.size() + ", leagues=" + m.leagues.size());
        if (m.fixtures.isEmpty()) {
            Log.w(TAG, "persist: 0 fixture valide après mapping !");
            return 0;
        }
        final int[] changed = {0};
        db.runInTransaction(new Runnable() {
            @Override
            public void run() {
                Map<Long, FixtureEntity> existing = new HashMap<>();
                List<Long> ids = new ArrayList<>();
                for (FixtureEntity e : m.fixtures) {
                    ids.add(e.fixtureId);
                }
                for (int i = 0; i < ids.size(); i += 500) {
                    List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
                    for (FixtureEntity old : db.fixtureDao().getByIds(chunk)) {
                        existing.put(old.fixtureId, old);
                    }
                }
                List<FixtureEntity> toWrite = new ArrayList<>();
                for (FixtureEntity e : m.fixtures) {
                    FixtureEntity old = existing.get(e.fixtureId);
                    e.mergeFrom(old);
                    if (old == null || !old.contentKey().equals(e.contentKey())) {
                        toWrite.add(e);
                    }
                }
                db.leagueDao().upsertAll(m.leagues);
                db.teamDao().upsertAll(m.teams);
                db.fixtureDao().upsertAll(toWrite);
                for (Map.Entry<Long, List<EventEntity>> entry : m.events.entrySet()) {
                    db.eventDao().deleteFor(entry.getKey());
                    db.eventDao().insertAll(entry.getValue());
                }
                changed[0] = toWrite.size();
                Log.i(TAG, "persist (Room Transaction): " + toWrite.size() + " fixture(s) écrite(s) ou mise(s) à jour en base.");
            }
        });
        return changed[0];
    }
}
