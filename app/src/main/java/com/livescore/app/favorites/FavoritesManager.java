package com.livescore.app.favorites;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.HashSet;
import java.util.Set;

/** Gestionnaire local des matchs et équipes favoris (SharedPreferences). */
public class FavoritesManager {

    private static final String PREF_NAME = "livescore_favorites";
    private static final String KEY_MATCHES = "favorite_matches";
    private static final String KEY_TEAMS = "favorite_teams";

    private static volatile FavoritesManager instance;
    private final SharedPreferences prefs;

    private final MutableLiveData<Set<Long>> favoriteMatchIdsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Set<Integer>> favoriteTeamIdsLiveData = new MutableLiveData<>();

    private FavoritesManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        notifyChanges();
    }

    public static FavoritesManager get(Context context) {
        if (instance == null) {
            synchronized (FavoritesManager.class) {
                if (instance == null) {
                    instance = new FavoritesManager(context);
                }
            }
        }
        return instance;
    }

    public boolean isMatchFavorite(long fixtureId) {
        Set<String> set = prefs.getStringSet(KEY_MATCHES, new HashSet<>());
        return set.contains(String.valueOf(fixtureId));
    }

    public boolean toggleMatchFavorite(long fixtureId) {
        Set<String> set = new HashSet<>(prefs.getStringSet(KEY_MATCHES, new HashSet<>()));
        String idStr = String.valueOf(fixtureId);
        boolean isFav;
        if (set.contains(idStr)) {
            set.remove(idStr);
            isFav = false;
        } else {
            set.add(idStr);
            isFav = true;
        }
        prefs.edit().putStringSet(KEY_MATCHES, set).apply();
        notifyChanges();
        return isFav;
    }

    public boolean isTeamFavorite(int teamId) {
        Set<String> set = prefs.getStringSet(KEY_TEAMS, new HashSet<>());
        return set.contains(String.valueOf(teamId));
    }

    public boolean toggleTeamFavorite(int teamId) {
        Set<String> set = new HashSet<>(prefs.getStringSet(KEY_TEAMS, new HashSet<>()));
        String idStr = String.valueOf(teamId);
        boolean isFav;
        if (set.contains(idStr)) {
            set.remove(idStr);
            isFav = false;
        } else {
            set.add(idStr);
            isFav = true;
        }
        prefs.edit().putStringSet(KEY_TEAMS, set).apply();
        notifyChanges();
        return isFav;
    }

    public Set<Long> getFavoriteMatchIds() {
        Set<String> set = prefs.getStringSet(KEY_MATCHES, new HashSet<>());
        Set<Long> result = new HashSet<>();
        for (String s : set) {
            try {
                result.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    public Set<Integer> getFavoriteTeamIds() {
        Set<String> set = prefs.getStringSet(KEY_TEAMS, new HashSet<>());
        Set<Integer> result = new HashSet<>();
        for (String s : set) {
            try {
                result.add(Integer.parseInt(s));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    public LiveData<Set<Long>> observeFavoriteMatchIds() {
        return favoriteMatchIdsLiveData;
    }

    public LiveData<Set<Integer>> observeFavoriteTeamIds() {
        return favoriteTeamIdsLiveData;
    }

    private void notifyChanges() {
        favoriteMatchIdsLiveData.postValue(getFavoriteMatchIds());
        favoriteTeamIdsLiveData.postValue(getFavoriteTeamIds());
    }
}
