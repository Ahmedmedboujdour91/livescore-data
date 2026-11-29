package com.livescore.app.sync;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.livescore.app.ServiceLocator;
import com.livescore.app.repository.FixtureRepository.SyncOutcome;

/** Synchronisation programmée (hors direct) : aujourd'hui, demain, hier. */
public class SyncWorker extends Worker {

    private static final String TAG = "LiveScore/Worker";
    private static final int MAX_RUN_ATTEMPTS = 3;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        SyncOutcome outcome = ServiceLocator.get(getApplicationContext()).repository.syncScheduled();
        if (outcome.ok) {
            Log.i(TAG, "Synchro programmée terminée (" + outcome.changed + " modification(s))");
            return Result.success();
        }
        boolean retry = outcome.error != null && outcome.error.isRetryable()
                && getRunAttemptCount() < MAX_RUN_ATTEMPTS;
        Log.w(TAG, "Synchro programmée en échec : " + (outcome.error == null ? "?" : outcome.error.kind)
                + (retry ? " -> nouvelle tentative" : " -> abandon jusqu'à la prochaine période"));
        return retry ? Result.retry() : Result.success();
    }
}
