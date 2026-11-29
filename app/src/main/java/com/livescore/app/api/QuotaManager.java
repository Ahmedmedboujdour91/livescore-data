package com.livescore.app.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.livescore.app.config.AppConfig;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Suit le budget de requêtes (formule gratuite : quota journalier réduit). Le compteur se remet à zéro
 * à 00:00 UTC. La valeur renvoyée par les en-têtes de l'API fait foi quand elle est disponible.
 */
public class QuotaManager {

    private static final String TAG = "LiveScore/Quota";
    private static final String K_DAY = "day";
    private static final String K_USED = "used";
    private static final String K_REMAINING = "remaining";
    private static final String K_MINUTE_REMAINING = "minute_remaining";
    private static final String K_MINUTE_AT = "minute_at";

    private final SharedPreferences prefs;

    public QuotaManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences("quota", Context.MODE_PRIVATE);
    }

    private static String todayUtc() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date());
    }

    private void rollIfNeeded() {
        String today = todayUtc();
        if (!today.equals(prefs.getString(K_DAY, ""))) {
            prefs.edit().putString(K_DAY, today).putInt(K_USED, 0).putInt(K_REMAINING, -1)
                    .putInt(K_MINUTE_REMAINING, -1).apply();
        }
    }

    public synchronized int remainingEstimate() {
        rollIfNeeded();
        int fromHeader = prefs.getInt(K_REMAINING, -1);
        if (fromHeader >= 0) {
            return fromHeader;
        }
        return Math.max(0, AppConfig.DAILY_REQUEST_LIMIT_ASSUMED - prefs.getInt(K_USED, 0));
    }

    /** Une requête en arrière-plan doit laisser une réserve ; une action manuelle peut l'utiliser. */
    public synchronized boolean canRequest(boolean userInitiated) {
        rollIfNeeded();
        int minuteRemaining = prefs.getInt(K_MINUTE_REMAINING, -1);
        long minuteAt = prefs.getLong(K_MINUTE_AT, 0L);
        if (minuteRemaining == 0 && System.currentTimeMillis() - minuteAt < 61_000L) {
            Log.w(TAG, "Limite par minute atteinte, requête différée");
            return false;
        }
        int floor = userInitiated ? 0 : AppConfig.DAILY_REQUEST_RESERVE;
        boolean ok = remainingEstimate() > floor;
        if (!ok) {
            Log.w(TAG, "Budget journalier insuffisant (restant=" + remainingEstimate() + ", seuil=" + floor + ")");
        }
        return ok;
    }

    public synchronized void recordRequest() {
        rollIfNeeded();
        prefs.edit().putInt(K_USED, prefs.getInt(K_USED, 0) + 1).apply();
    }

    public synchronized void updateFromHeaders(Integer dailyRemaining, Integer minuteRemaining) {
        rollIfNeeded();
        SharedPreferences.Editor e = prefs.edit();
        if (dailyRemaining != null && dailyRemaining >= 0) {
            e.putInt(K_REMAINING, dailyRemaining);
        }
        if (minuteRemaining != null && minuteRemaining >= 0) {
            e.putInt(K_MINUTE_REMAINING, minuteRemaining).putLong(K_MINUTE_AT, System.currentTimeMillis());
        }
        e.apply();
        Log.d(TAG, "Quota restant: jour=" + dailyRemaining + " minute=" + minuteRemaining);
    }

    /** Intervalle de rafraîchissement du direct (premier plan), plus espacé quand le budget baisse. */
    public int recommendedLiveIntervalMs() {
        int rem = remainingEstimate();
        if (rem > 70) {
            return 120_000;
        } else if (rem > 40) {
            return 180_000;
        } else if (rem > 20) {
            return 300_000;
        } else if (rem > AppConfig.DAILY_REQUEST_RESERVE) {
            return 600_000;
        }
        return -1;
    }
}
