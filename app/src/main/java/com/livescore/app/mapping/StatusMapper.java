package com.livescore.app.mapping;

import android.content.Context;

import com.livescore.app.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Correspondance des codes de statut API-Football vers des catégories et libellés français. */
public final class StatusMapper {

    public enum Category { UPCOMING, LIVE, FINISHED, POSTPONED, CANCELLED, UNKNOWN }

    public static final List<String> LIVE_CODES =
            Collections.unmodifiableList(Arrays.asList("1H", "HT", "2H", "ET", "BT", "P", "SUSP", "INT", "LIVE"));
    public static final List<String> FINISHED_CODES =
            Collections.unmodifiableList(Arrays.asList("FT", "AET", "PEN"));

    private StatusMapper() {
    }

    public static Category category(String code) {
        if (code == null) {
            return Category.UNKNOWN;
        }
        switch (code) {
            case "TBD":
            case "NS":
                return Category.UPCOMING;
            case "1H":
            case "HT":
            case "2H":
            case "ET":
            case "BT":
            case "P":
            case "SUSP":
            case "INT":
            case "LIVE":
                return Category.LIVE;
            case "FT":
            case "AET":
            case "PEN":
                return Category.FINISHED;
            case "PST":
                return Category.POSTPONED;
            case "CANC":
            case "ABD":
            case "AWD":
            case "WO":
                return Category.CANCELLED;
            default:
                return Category.UNKNOWN;
        }
    }

    /** Libellé affiché : minute pour les périodes jouées, texte pour les autres statuts. */
    public static String label(Context ctx, String code, Integer elapsed, Integer penHome, Integer penAway) {
        if (code == null) {
            return ctx.getString(R.string.status_unknown);
        }
        switch (code) {
            case "TBD":
                return ctx.getString(R.string.status_tbd);
            case "NS":
                return ctx.getString(R.string.status_upcoming);
            case "1H":
            case "2H":
            case "ET":
            case "LIVE":
                if (elapsed != null) {
                    return elapsed + "'";
                }
                return "ET".equals(code) ? ctx.getString(R.string.status_extra_time)
                        : ctx.getString(R.string.status_live);
            case "HT":
                return ctx.getString(R.string.status_halftime);
            case "BT":
                return ctx.getString(R.string.status_break);
            case "P":
                return ctx.getString(R.string.status_penalties);
            case "SUSP":
                return ctx.getString(R.string.status_suspended);
            case "INT":
                return ctx.getString(R.string.status_interrupted);
            case "FT":
                return ctx.getString(R.string.status_finished);
            case "AET":
                return ctx.getString(R.string.status_finished_aet);
            case "PEN":
                if (penHome != null && penAway != null) {
                    return ctx.getString(R.string.status_finished_pen, penHome, penAway);
                }
                return ctx.getString(R.string.status_finished_pen_nodetail);
            case "PST":
                return ctx.getString(R.string.status_postponed);
            case "CANC":
                return ctx.getString(R.string.status_cancelled);
            case "ABD":
                return ctx.getString(R.string.status_abandoned);
            case "AWD":
                return ctx.getString(R.string.status_awarded);
            case "WO":
                return ctx.getString(R.string.status_walkover);
            default:
                return ctx.getString(R.string.status_unknown);
        }
    }
}
