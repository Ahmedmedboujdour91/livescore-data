package com.livescore.app.mapping;

import static org.junit.Assert.assertEquals;

import com.livescore.app.mapping.StatusMapper.Category;

import org.junit.Test;

public class StatusMapperTest {

    @Test
    public void categories() {
        assertEquals(Category.UPCOMING, StatusMapper.category("NS"));
        assertEquals(Category.UPCOMING, StatusMapper.category("TBD"));
        for (String s : new String[]{"1H", "HT", "2H", "ET", "BT", "P", "SUSP", "INT", "LIVE"}) {
            assertEquals(s, Category.LIVE, StatusMapper.category(s));
        }
        for (String s : new String[]{"FT", "AET", "PEN"}) {
            assertEquals(s, Category.FINISHED, StatusMapper.category(s));
        }
        assertEquals(Category.POSTPONED, StatusMapper.category("PST"));
        assertEquals(Category.CANCELLED, StatusMapper.category("CANC"));
        assertEquals(Category.UNKNOWN, StatusMapper.category("XYZ"));
        assertEquals(Category.UNKNOWN, StatusMapper.category(null));
    }
}
