package com.livescore.app.mapping;

import android.util.Log;

import com.livescore.app.api.ApiFootballModels.SportApiFixture;
import com.livescore.app.db.EventEntity;
import com.livescore.app.db.FixtureEntity;
import com.livescore.app.db.LeagueEntity;
import com.livescore.app.db.TeamEntity;
import com.livescore.app.util.Dates;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Convertit les objets SportAPI.ai en entités locales Room en utilisant CompetitionMapper.
 */
public final class FixtureMapper {

    private static final String TAG = "LiveScore/Mapping";

    public static final class Result {
        public final List<FixtureEntity> fixtures = new ArrayList<>();
        public final List<TeamEntity> teams = new ArrayList<>();
        public final List<LeagueEntity> leagues = new ArrayList<>();
        public final Map<Long, List<EventEntity>> events = new HashMap<>();
        public int rejected;
    }

    public Result map(List<SportApiFixture> input) {
        Result r = new Result();
        if (input == null) {
            return r;
        }
        Map<Long, FixtureEntity> byId = new LinkedHashMap<>();
        Map<Integer, TeamEntity> teams = new LinkedHashMap<>();
        Map<Integer, LeagueEntity> leagues = new LinkedHashMap<>();
        long now = Dates.nowSec();

        for (SportApiFixture f : input) {
            if (f == null || f.id == null) {
                r.rejected++;
                Log.w(TAG, "Match ignoré : identifiant absent");
                continue;
            }

            CompetitionMapper.ResolvedLeague rl = CompetitionMapper.resolve(f.league_id, f.league_name, f.league_zone);

            FixtureEntity e = new FixtureEntity();
            e.fixtureId = f.id;
            e.leagueId = rl.id;
            e.leagueName = rl.name;
            e.leagueCountry = rl.country;
            e.leagueLogo = blankToNull(f.league_logo) != null ? blankToNull(f.league_logo) : rl.logo;

            e.homeTeamName = f.home_team != null ? f.home_team : "Domicile";
            e.homeTeamId = Math.abs(e.homeTeamName.hashCode());
            e.homeTeamLogo = blankToNull(f.home_logo);

            e.awayTeamName = f.away_team != null ? f.away_team : "Extérieur";
            e.awayTeamId = Math.abs(e.awayTeamName.hashCode());
            e.awayTeamLogo = blankToNull(f.away_logo);

            e.kickoffEpoch = f.timestamp != null && f.timestamp > 0 ? f.timestamp : now;
            e.statusShort = f.status != null ? f.status.trim().toUpperCase(Locale.ROOT) : "NS";
            e.homeGoals = f.home_score;
            e.awayGoals = f.away_score;
            e.lastUpdated = now;

            byId.put(e.fixtureId, e);

            TeamEntity th = new TeamEntity();
            th.teamId = e.homeTeamId;
            th.name = e.homeTeamName;
            th.logo = e.homeTeamLogo;
            teams.put(th.teamId, th);

            TeamEntity ta = new TeamEntity();
            ta.teamId = e.awayTeamId;
            ta.name = e.awayTeamName;
            ta.logo = e.awayTeamLogo;
            teams.put(ta.teamId, ta);

            LeagueEntity le = new LeagueEntity();
            le.leagueId = e.leagueId;
            le.name = e.leagueName;
            le.country = e.leagueCountry;
            le.logo = e.leagueLogo;
            leagues.put(le.leagueId, le);
        }

        r.fixtures.addAll(byId.values());
        r.teams.addAll(teams.values());
        r.leagues.addAll(leagues.values());
        if (r.rejected > 0) {
            Log.w(TAG, r.rejected + " élément(s) rejeté(s) sur " + input.size());
        }
        return r;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String blankToNull(String s) {
        return isBlank(s) ? null : s;
    }
}
