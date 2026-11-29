package com.livescore.app.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Base locale. Aucun fallbackToDestructiveMigration volontairement : l'historique des matchs doit être
 * conservé. Toute évolution du schéma demandera une Migration explicite.
 */
@Database(entities = {FixtureEntity.class, EventEntity.class, TeamEntity.class, LeagueEntity.class},
        version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract FixtureDao fixtureDao();

    public abstract EventDao eventDao();

    public abstract TeamDao teamDao();

    public abstract LeagueDao leagueDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class,
                            "livescore.db").build();
                }
            }
        }
        return instance;
    }
}
