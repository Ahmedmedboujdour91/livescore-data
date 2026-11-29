package com.livescore.app.mapping;

import static org.junit.Assert.assertEquals;

import com.livescore.app.db.FixtureEntity;
import com.livescore.app.model.json.CountryFixtures;

import org.junit.Test;

import java.util.Collections;
import java.util.List;

public class JsonExporterTest {

    @Test
    public void exportsExistingStructureFields() {
        FixtureEntity f = new FixtureEntity();
        f.fixtureId = 1;
        f.leagueId = 39;
        f.leagueName = "Premier League";
        f.leagueCountry = "England";
        f.leagueFlag = "https://flag/gb.png";
        f.homeTeamName = "Manchester City";
        f.awayTeamName = "Fulham";
        f.statusShort = "NS";
        // Sat 21 Nov 2026 12:30 UTC
        f.kickoffEpoch = 1795264200L;
        List<CountryFixtures> out = JsonExporter.exportFixtures(Collections.singletonList(f));
        assertEquals(1, out.size());
        assertEquals("England", out.get(0).countryName);
        assertEquals("Premier League", out.get(0).competitions.get(0).competitionName);
        assertEquals("Manchester City", out.get(0).competitions.get(0).fixtures.get(0).homeTeam);
        assertEquals("Upcoming", out.get(0).competitions.get(0).fixtures.get(0).status);
        assertEquals("Sat, 21 Nov, 12:30", out.get(0).competitions.get(0).fixtures.get(0).matchTime);
    }
}
