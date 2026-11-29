package com.livescore.app.ui;

import com.livescore.app.db.FixtureEntity;
import com.livescore.app.model.FixtureMode;

import java.util.ArrayList;
import java.util.List;

/** Construit les lignes de matchs. */
public final class RowBuilder {

    private RowBuilder() {
    }

    public static List<Row> build(FixtureMode mode, List<FixtureEntity> fixtures) {
        List<Row> rows = new ArrayList<>();
        if (fixtures == null) {
            return rows;
        }
        for (FixtureEntity f : fixtures) {
            rows.add(new Row(f));
        }
        return rows;
    }
}
