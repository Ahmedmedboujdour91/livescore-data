package com.livescore.app.ui;

import com.livescore.app.db.FixtureEntity;

/** Ligne de la liste (match avec en-tête de compétition intégré). */
public final class Row {

    public final FixtureEntity fixture;

    public Row(FixtureEntity fixture) {
        this.fixture = fixture;
    }

    public String contentKey() {
        return fixture.contentKey();
    }
}
