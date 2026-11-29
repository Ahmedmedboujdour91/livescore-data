package com.livescore.app;

import android.content.Context;

import com.livescore.app.api.GitHubJsonClient;
import com.livescore.app.api.QuotaManager;
import com.livescore.app.db.AppDatabase;
import com.livescore.app.repository.FixtureRepository;
import com.livescore.app.sync.ForegroundRefresher;
import com.livescore.app.sync.SyncStatus;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Composition manuelle des dépendances (pas de framework d'injection). */
public final class ServiceLocator {

    private static volatile ServiceLocator instance;

    public final ExecutorService io = Executors.newSingleThreadExecutor();
    public final QuotaManager quota;
    public final SyncStatus status = new SyncStatus();
    public final FixtureRepository repository;
    public final ForegroundRefresher refresher;

    private ServiceLocator(Context context) {
        Context app = context.getApplicationContext();
        quota = new QuotaManager(app);
        GitHubJsonClient client = new GitHubJsonClient(app);
        repository = new FixtureRepository(app, AppDatabase.get(app), client, quota);
        refresher = new ForegroundRefresher(app, repository, quota, status, io);
    }

    public static ServiceLocator get(Context context) {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator(context);
                }
            }
        }
        return instance;
    }
}
