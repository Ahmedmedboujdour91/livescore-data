package com.livescore.app.mapping;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.livescore.app.api.ApiFootballModels.SportApiResponse;
import com.livescore.app.db.FixtureEntity;

import org.junit.Test;

import java.lang.reflect.Type;

/**
 * Jeu de test pour le mapper de fixtures SportAPI.ai et CompetitionMapper.
 */
public class FixtureMapperTest {

    private static final String SAMPLE = "{"
            + "\"success\":true,"
            + "\"date\":\"2026-11-26\","
            + "\"data\":["
            // 0 : match en cours
            + "{\"id\":1001,\"league_name\":\"Ligue 1\",\"league_id\":61,\"league_logo\":\"l.png\","
            + "\"home_team\":\"Home FC\",\"away_team\":\"Away FC\",\"home_logo\":\"h.png\",\"away_logo\":\"\","
            + "\"home_score\":2,\"away_score\":1,\"status\":\"2H\",\"timestamp\":1795809600},"
            // 1 : doublon de 1001 (la dernière occurrence gagne)
            + "{\"id\":1001,\"league_name\":\"Ligue 1\",\"home_team\":\"Home FC\",\"away_team\":\"Away FC\","
            + "\"home_score\":2,\"away_score\":1,\"status\":\"2H\",\"timestamp\":1795809600},"
            // 2 : sans identifiant -> rejeté
            + "{\"league_name\":\"Ligue 1\",\"home_team\":\"X\",\"away_team\":\"Y\"},"
            // 3 : à venir, sans score
            + "{\"id\":1003,\"league_name\":\"Premier League\",\"league_id\":39,"
            + "\"home_team\":\"Arsenal\",\"away_team\":\"City\",\"status\":\"NS\",\"timestamp\":1795805100}"
            + "]}";

    private static final Type TYPE = new TypeToken<SportApiResponse>() { }.getType();

    @Test
    public void mapsDeduplicatesAndRejects() {
        SportApiResponse env = new Gson().fromJson(SAMPLE, TYPE);
        FixtureMapper.Result r = new FixtureMapper().map(env.data);

        assertEquals(2, r.fixtures.size());
        assertEquals(1, r.rejected);

        FixtureEntity live = r.fixtures.get(0);
        assertEquals(1001L, live.fixtureId);
        assertEquals("2H", live.statusShort);
        assertEquals(Integer.valueOf(2), live.homeGoals);
        assertEquals(Integer.valueOf(1), live.awayGoals);

        FixtureEntity upcoming = r.fixtures.get(1);
        assertEquals(1003L, upcoming.fixtureId);
        assertEquals("NS", upcoming.statusShort);
        assertEquals(1795805100L, upcoming.kickoffEpoch);
        assertNull(upcoming.homeGoals);
        assertNull(upcoming.awayGoals);
    }

    @Test
    public void mergeKeepsOldValuesWhenMissing() {
        FixtureEntity old = new FixtureEntity();
        old.homeGoals = 1;
        old.leagueLogo = "l.png";
        FixtureEntity fresh = new FixtureEntity();
        fresh.homeGoals = 2;
        fresh.mergeFrom(old);
        assertEquals(Integer.valueOf(2), fresh.homeGoals);
        assertEquals("l.png", fresh.leagueLogo);
    }

    @Test
    public void testsStrictCompetitionResolution() {
        // 1. England Premier League (39) vs Bangladesh Premier League
        CompetitionMapper.ResolvedLeague engPl = CompetitionMapper.resolve(24, "Premier League", "England");
        assertEquals(39, engPl.id);
        assertEquals("England", engPl.country);

        CompetitionMapper.ResolvedLeague bgPl = CompetitionMapper.resolve(null, "Bangladesh Premier League", "Bangladesh");
        System.out.println("DEBUG bgPl.id = " + bgPl.id + ", name=" + bgPl.name + ", country=" + bgPl.country);
        assertTrue(bgPl.id != 39);

        // 2. Bundesliga (78) vs 2. Bundesliga
        CompetitionMapper.ResolvedLeague bundes = CompetitionMapper.resolve(null, "Bundesliga", "Germany");
        assertEquals(78, bundes.id);
        assertEquals("Germany", bundes.country);

        CompetitionMapper.ResolvedLeague bundes2 = CompetitionMapper.resolve(null, "2. Bundesliga", "Germany");
        System.out.println("DEBUG bundes2.id = " + bundes2.id + ", name=" + bundes2.name);
        assertTrue(bundes2.id != 78);

        // 3. Serie A Italy (135) vs Brazil Serie A
        CompetitionMapper.ResolvedLeague serieA = CompetitionMapper.resolve(null, "Serie A", "Italy");
        assertEquals(135, serieA.id);
        assertEquals("Italy", serieA.country);

        CompetitionMapper.ResolvedLeague serieABrazil = CompetitionMapper.resolve(null, "Serie A", "Brazil");
        assertTrue(serieABrazil.id != 135);

        // 4. UEFA Champions League (2) vs CAF Champions League
        CompetitionMapper.ResolvedLeague ucl = CompetitionMapper.resolve(18, "UEFA Champions League", "Europe");
        assertEquals(2, ucl.id);
        assertEquals("Europe", ucl.country);

        CompetitionMapper.ResolvedLeague cafUcl = CompetitionMapper.resolve(null, "CAF Champions League", "Africa");
        assertTrue(cafUcl.id != 2);
    }
}
