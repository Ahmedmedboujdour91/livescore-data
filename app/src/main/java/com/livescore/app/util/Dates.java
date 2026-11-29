package com.livescore.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Conversions de dates basées sur UTC pour l'alignement avec les flux JSON GitHub. */
public final class Dates {

    private Dates() {
    }

    public static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    /** Début (inclus) et fin (exclue) du jour UTC décalé de offsetDays, en secondes epoch (exact math 86400s). */
    public static long[] dayRangeEpoch(int offsetDays) {
        long nowSec = nowSec();
        long secondsPerDay = 86400L;
        // Align to UTC day start (00:00:00 UTC)
        // Note: System.currentTimeMillis() is UTC epoch milliseconds
        long currentDayStart = (nowSec / secondsPerDay) * secondsPerDay;
        long start = currentDayStart + (offsetDays * secondsPerDay);
        long end = start + secondsPerDay;
        return new long[]{start, end};
    }

    /** Date au format yyyy-MM-dd en UTC, utilisée comme paramètre "date" de l'API. */
    public static String apiDate(int offsetDays) {
        long targetMillis = (nowSec() + (offsetDays * 86400L)) * 1000L;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date(targetMillis));
    }

    public static String timeZoneId() {
        return TimeZone.getDefault().getID();
    }

    public static String formatTime(long epochSec) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date(epochSec * 1000L));
    }

    public static String formatDay(long epochSec) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d MMMM", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String s = sdf.format(new Date(epochSec * 1000L));
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Format de MatchTime du JSON existant, par exemple "Sat, 21 Nov, 12:30". */
    public static String formatJsonMatchTime(long epochSec, String timeZoneId) {
        SimpleDateFormat f = new SimpleDateFormat("EEE, d MMM, HH:mm", Locale.ENGLISH);
        f.setTimeZone(TimeZone.getTimeZone(timeZoneId));
        return f.format(new Date(epochSec * 1000L));
    }
}
