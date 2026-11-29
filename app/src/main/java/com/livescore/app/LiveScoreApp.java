package com.livescore.app;

import android.app.Application;
import android.util.Log;

import com.livescore.app.model.json.JsonModelParser;
import com.livescore.app.model.json.LiveScoreRoot;
import com.livescore.app.sync.SyncScheduler;

public class LiveScoreApp extends Application {

    private static final String TAG = "LiveScore/App";

    @Override
    public void onCreate() {
        super.onCreate();
        SyncScheduler.schedule(this);
        // Validation du JSON existant (assets/livescore.json) : uniquement des logs, aucune donnée affichée.
        ServiceLocator.get(this).io.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    LiveScoreRoot root = JsonModelParser.loadFromAssets(LiveScoreApp.this, "livescore.json");
                    Log.i(TAG, "livescore.json lu : tables=" + size(root.tables) + ", pays="
                            + size(root.footballFixtures) + ", pubs=" + size(root.customInterAds)
                            + ", config=" + (root.playerConfig != null));
                } catch (Exception e) {
                    Log.e(TAG, "livescore.json illisible : " + e.getMessage());
                }
            }
        });
    }

    private static int size(java.util.List<?> l) {
        return l == null ? 0 : l.size();
    }
}
