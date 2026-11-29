package com.livescore.app.model;

import com.livescore.app.R;

/** Main TV screen tabs (Live, Today, Tomorrow). */
public enum FixtureMode {
    LIVE(R.string.tab_live, R.string.empty_live),
    TODAY(R.string.tab_today, R.string.empty_today),
    TOMORROW(R.string.tab_tomorrow, R.string.empty_tomorrow);

    public final int titleRes;
    public final int emptyRes;

    FixtureMode(int titleRes, int emptyRes) {
        this.titleRes = titleRes;
        this.emptyRes = emptyRes;
    }
}
