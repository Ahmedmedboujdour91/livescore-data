package com.livescore.app.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.livescore.app.api.QuotaManager;
import com.livescore.app.model.FixtureMode;
import com.livescore.app.repository.FixtureRepository;
import com.livescore.app.repository.FixtureRepository.SyncOutcome;

import java.util.concurrent.ExecutorService;

/**
 * Actualisation quand l'application est visible : démarre dans onStart, s'arrête dans onStop.
 * La cadence suit le budget de requêtes restant ; le direct n'est interrogé que si un match est en cours
 * ou imminent.
 */
public class ForegroundRefresher {

    private static final String TAG = "LiveScore/Refresher";
    private static final long QUOTA_RECHECK_MS = 10L * 60_000L;

    private final Context appContext;
    private final FixtureRepository repository;
    private final QuotaManager quota;
    private final SyncStatus status;
    private final ExecutorService io;
    private final Handler main = new Handler(Looper.getMainLooper());

    private boolean running;
    private int generation;

    public ForegroundRefresher(Context context, FixtureRepository repository, QuotaManager quota,
                               SyncStatus status, ExecutorService io) {
        this.appContext = context.getApplicationContext();
        this.repository = repository;
        this.quota = quota;
        this.status = status;
        this.io = io;
    }

    /** À appeler depuis le thread principal. */
    public void start() {
        if (running) {
            return;
        }
        running = true;
        generation++;
        scheduleTick(0L, generation);
    }

    /** À appeler depuis le thread principal. */
    public void stop() {
        running = false;
        generation++;
        main.removeCallbacksAndMessages(null);
    }

    private void scheduleTick(long delayMs, final int gen) {
        main.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (running && gen == generation) {
                    tick(gen);
                }
            }
        }, delayMs);
    }

    private void tick(final int gen) {
        io.execute(new Runnable() {
            @Override
            public void run() {
                SyncOutcome scheduled = repository.syncScheduled();
                SyncOutcome live = repository.shouldPollLive() ? repository.syncLive(false) : null;
                report(live != null && !live.ok ? live : scheduled);
                int interval = quota.recommendedLiveIntervalMs();
                final long next = interval > 0 ? interval : QUOTA_RECHECK_MS;
                Log.d(TAG, "Prochaine actualisation dans " + next / 1000 + " s");
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (running && gen == generation) {
                            scheduleTick(next, gen);
                        }
                    }
                });
            }
        });
    }

    /** Actualisation demandée par l'utilisateur (tirer pour actualiser). onDone est appelé sur le thread principal. */
    public void refresh(final FixtureMode mode, final Runnable onDone) {
        io.execute(new Runnable() {
            @Override
            public void run() {
                SyncOutcome outcome;
                switch (mode) {
                    case LIVE:
                        outcome = repository.syncLive(true);
                        break;
                    case TODAY:
                        outcome = repository.syncDay(0, true, true);
                        break;
                    case TOMORROW:
                        outcome = repository.syncDay(1, true, true);
                        break;
                    default:
                        outcome = repository.syncDay(-1, true, true);
                        break;
                }
                report(outcome);
                main.post(onDone);
            }
        });
    }

    private void report(SyncOutcome outcome) {
        if (outcome.ok) {
            status.post(null);
        } else if (outcome.error != null) {
            status.post(ErrorMessages.text(appContext, outcome.error));
        }
    }
}
