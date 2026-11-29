package com.livescore.app.mapping;

import com.livescore.app.config.AppConfig;

import java.util.Locale;

/**
 * Mappeur centralisé et strict des compétitions SportAPI.ai vers les IDs officiels de l'application.
 */
public final class CompetitionMapper {

    public static final class ResolvedLeague {
        public final int id;
        public final String name;
        public final String country;
        public final String logo;

        public ResolvedLeague(int id, String name, String country, String logo) {
            this.id = id;
            this.name = name;
            this.country = country;
            this.logo = logo;
        }
    }

    private CompetitionMapper() {
    }

    public static ResolvedLeague resolve(Integer rawLeagueId, String rawLeagueName, String rawZone) {
        String name = rawLeagueName != null ? rawLeagueName.trim() : "";
        String zone = rawZone != null ? rawZone.trim().toLowerCase(Locale.ROOT) : "";
        String lowerName = name.toLowerCase(Locale.ROOT);

        // 1. UEFA Champions League
        if (lowerName.contains("champions league")) {
            if (!lowerName.contains("caf") && !lowerName.contains("concacaf") && !lowerName.contains("afc") 
                    && !lowerName.contains("women") && !lowerName.contains("youth") && !lowerName.contains("qualification")
                    && !zone.contains("africa") && !zone.contains("asia") && !zone.contains("concacaf")) {
                return new ResolvedLeague(AppConfig.CHAMPIONS_LEAGUE_ID, "UEFA Champions League", "Europe", "https://media.api-sports.io/football/leagues/2.png");
            }
        }

        // 2. UEFA Europa League
        if ((lowerName.contains("europa league") || lowerName.contains("uefa europa")) && !lowerName.contains("conference")) {
            return new ResolvedLeague(AppConfig.EUROPA_LEAGUE_ID, "UEFA Europa League", "Europe", "https://media.api-sports.io/football/leagues/3.png");
        }

        // 3. Premier League (England) - SportAPI ID 24 or name "Premier League" in England
        if (lowerName.contains("premier league")) {
            if (rawLeagueId != null && rawLeagueId == 24) {
                return new ResolvedLeague(AppConfig.PREMIER_LEAGUE_ID, "Premier League", "England", "https://media.api-sports.io/football/leagues/39.png");
            }
            if (!lowerName.contains("nigeria") && !lowerName.contains("kenya") && !lowerName.contains("egypt") 
                    && !lowerName.contains("ghana") && !lowerName.contains("uganda") && !lowerName.contains("zimbabwe")
                    && !lowerName.contains("malta") && !lowerName.contains("thailand") && !lowerName.contains("bangladesh")
                    && !lowerName.contains("south africa") && !lowerName.contains("tanzania") && !lowerName.contains("ukraine")) {
                if (zone.isEmpty() || zone.contains("england") || zone.contains("gb-eng") || zone.contains("united kingdom")) {
                    return new ResolvedLeague(AppConfig.PREMIER_LEAGUE_ID, "Premier League", "England", "https://media.api-sports.io/football/leagues/39.png");
                }
            }
        }

        // 4. LaLiga (Spain)
        if (lowerName.contains("laliga") || lowerName.contains("la liga") || lowerName.contains("spanish la liga") || lowerName.contains("primera division")) {
            if (!lowerName.contains("segunda") && !lowerName.contains("b") && !lowerName.contains("chile") 
                    && !lowerName.contains("mexico") && !lowerName.contains("argentina") && !lowerName.contains("peru")) {
                if (zone.isEmpty() || zone.contains("spain") || zone.contains("es")) {
                    return new ResolvedLeague(AppConfig.LALIGA_ID, "LaLiga", "Spain", "https://media.api-sports.io/football/leagues/140.png");
                }
            }
        }

        // 5. Bundesliga (Germany First Division)
        if (lowerName.contains("bundesliga")) {
            if (!lowerName.contains("2.") && !lowerName.contains("ii") && !lowerName.contains("regional") 
                    && !lowerName.contains("austria") && !lowerName.contains("women") && !lowerName.contains("frauen")) {
                if (zone.isEmpty() || zone.contains("germany") || zone.contains("de")) {
                    return new ResolvedLeague(AppConfig.BUNDESLIGA_ID, "Bundesliga", "Germany", "https://media.api-sports.io/football/leagues/78.png");
                }
            }
        }

        // 6. Serie A (Italy)
        if (lowerName.contains("serie a")) {
            if (!lowerName.contains("brazil") && !lowerName.contains("brasileiro") && !lowerName.contains("brazilian")
                    && !lowerName.contains("femminile") && !lowerName.contains("women") && !lowerName.contains("serie b") 
                    && !lowerName.contains("serie c") && !lowerName.contains("ecuador")) {
                if (!zone.contains("brazil") && !zone.contains("ecuador") && (zone.isEmpty() || zone.contains("italy") || zone.contains("it"))) {
                    return new ResolvedLeague(AppConfig.SERIE_A_ID, "Serie A", "Italy", "https://media.api-sports.io/football/leagues/135.png");
                }
            }
        }

        // 7. Ligue 1 (France)
        if (lowerName.contains("ligue 1")) {
            if (!lowerName.contains("algeria") && !lowerName.contains("congo") && !lowerName.contains("mauritania") 
                    && !lowerName.contains("mali") && !lowerName.contains("guinea")) {
                if (zone.isEmpty() || zone.contains("france") || zone.contains("fr")) {
                    return new ResolvedLeague(AppConfig.LIGUE_1_ID, "Ligue 1", "France", "https://media.api-sports.io/football/leagues/61.png");
                }
            }
        }

        // 8. Major League Soccer (MLS)
        if (lowerName.contains("mls") || lowerName.contains("major league soccer")) {
            return new ResolvedLeague(AppConfig.MLS_ID, "Major League Soccer", "USA", "https://media.api-sports.io/football/leagues/253.png");
        }

        // 9. World Cup
        if (lowerName.contains("world cup") && !lowerName.contains("qualification")) {
            return new ResolvedLeague(AppConfig.WORLD_CUP_ID, "FIFA World Cup", "World", "https://media.api-sports.io/football/leagues/1.png");
        }

        // Fallback for tracked raw IDs if any
        if (AppConfig.isTracked(rawLeagueId)) {
            for (AppConfig.CompetitionInfo info : AppConfig.ALLOWED_COMPETITIONS) {
                if (info.id == rawLeagueId) {
                    return new ResolvedLeague(info.id, info.name, "International", info.logoUrl);
                }
            }
        }

        int fallbackId = rawLeagueId != null ? rawLeagueId : (!name.isEmpty() ? Math.abs(name.hashCode()) : 1);
        String fallbackName = !name.isEmpty() ? name : "Championnat";
        return new ResolvedLeague(fallbackId, fallbackName, "International", null);
    }
}
