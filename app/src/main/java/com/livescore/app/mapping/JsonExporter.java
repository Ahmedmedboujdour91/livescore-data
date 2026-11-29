package com.livescore.app.mapping;

import com.livescore.app.config.AppConfig;
import com.livescore.app.db.FixtureEntity;
import com.livescore.app.model.json.CompetitionFixtures;
import com.livescore.app.model.json.CountryFixtures;
import com.livescore.app.model.json.FixtureItem;
import com.livescore.app.util.Dates;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reconstruit la section "FootballFixtures" de la structure JSON existante à partir du cache local.
 * Seuls les champs existants sont écrits. "Status" reste "Upcoming" pour les matchs à venir ; les autres
 * valeurs (Live, Finished, Postponed, Cancelled) sont de NOUVELLES valeurs à valider.
 */
public final class JsonExporter {

    private JsonExporter() {
    }

    public static List<CountryFixtures> exportFixtures(List<FixtureEntity> fixtures) {
        Map<String, CountryFixtures> countries = new LinkedHashMap<>();
        Map<String, CompetitionFixtures> competitions = new LinkedHashMap<>();
        for (FixtureEntity f : fixtures) {
            String country = f.leagueCountry == null ? "" : f.leagueCountry;
            CountryFixtures c = countries.get(country);
            if (c == null) {
                c = new CountryFixtures();
                c.countryName = country;
                c.countryFlag = f.leagueFlag == null ? "" : f.leagueFlag;
                c.competitions = new ArrayList<>();
                countries.put(country, c);
            }
            String compKey = country + "|" + f.leagueId;
            CompetitionFixtures comp = competitions.get(compKey);
            if (comp == null) {
                comp = new CompetitionFixtures();
                comp.competitionName = f.leagueName;
                comp.fixtures = new ArrayList<>();
                competitions.put(compKey, comp);
                c.competitions.add(comp);
            }
            FixtureItem item = new FixtureItem();
            item.homeTeam = f.homeTeamName;
            item.awayTeam = f.awayTeamName;
            item.homeTeamLogo = f.homeTeamLogo == null ? "" : f.homeTeamLogo;
            item.awayTeamLogo = f.awayTeamLogo == null ? "" : f.awayTeamLogo;
            item.matchTime = Dates.formatJsonMatchTime(f.kickoffEpoch, AppConfig.JSON_EXPORT_TIME_ZONE);
            item.status = statusText(f.statusShort);
            comp.fixtures.add(item);
        }
        return new ArrayList<>(countries.values());
    }

    static String statusText(String code) {
        switch (StatusMapper.category(code)) {
            case UPCOMING:
                return "Upcoming";
            case LIVE:
                return "Live";
            case FINISHED:
                return "Finished";
            case POSTPONED:
                return "Postponed";
            case CANCELLED:
                return "Cancelled";
            default:
                return "Unknown";
        }
    }
}
