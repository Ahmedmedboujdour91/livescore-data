package com.livescore.app.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Constantes de configuration de l'application. */
public final class AppConfig {

    private AppConfig() {
    }

    public static final class CompetitionInfo {
        public final int id;
        public final String name;
        public final String logoUrl;

        public CompetitionInfo(int id, String name, String logoUrl) {
            this.id = id;
            this.name = name;
            this.logoUrl = logoUrl;
        }
    }

    /**
     * Les 9 compétitions autorisées (identifiants API-Football v3) :
     * 1. UEFA Champions League : 2
     * 2. UEFA Europa League : 3
     * 3. Premier League : 39
     * 4. LaLiga : 140
     * 5. Bundesliga : 78
     * 6. Serie A : 135
     * 7. Ligue 1 : 61
     * 8. Major League Soccer (MLS) : 253
     * 9. FIFA World Cup : 1
     */
    public static final int CHAMPIONS_LEAGUE_ID = 2;
    public static final int EUROPA_LEAGUE_ID = 3;
    public static final int PREMIER_LEAGUE_ID = 39;
    public static final int LALIGA_ID = 140;
    public static final int BUNDESLIGA_ID = 78;
    public static final int SERIE_A_ID = 135;
    public static final int LIGUE_1_ID = 61;
    public static final int MLS_ID = 253;
    public static final int WORLD_CUP_ID = 1;

    public static final int[] TRACKED_LEAGUE_IDS = {
            CHAMPIONS_LEAGUE_ID,
            EUROPA_LEAGUE_ID,
            PREMIER_LEAGUE_ID,
            LALIGA_ID,
            BUNDESLIGA_ID,
            SERIE_A_ID,
            LIGUE_1_ID,
            MLS_ID,
            WORLD_CUP_ID
    };

    public static final List<CompetitionInfo> ALLOWED_COMPETITIONS;
    static {
        List<CompetitionInfo> list = new ArrayList<>();
        list.add(new CompetitionInfo(CHAMPIONS_LEAGUE_ID, "Champions League", "https://media.api-sports.io/football/leagues/2.png"));
        list.add(new CompetitionInfo(EUROPA_LEAGUE_ID, "Europa League", "https://media.api-sports.io/football/leagues/3.png"));
        list.add(new CompetitionInfo(PREMIER_LEAGUE_ID, "Premier League", "https://media.api-sports.io/football/leagues/39.png"));
        list.add(new CompetitionInfo(LALIGA_ID, "LaLiga", "https://media.api-sports.io/football/leagues/140.png"));
        list.add(new CompetitionInfo(BUNDESLIGA_ID, "Bundesliga", "https://media.api-sports.io/football/leagues/78.png"));
        list.add(new CompetitionInfo(SERIE_A_ID, "Serie A", "https://media.api-sports.io/football/leagues/135.png"));
        list.add(new CompetitionInfo(LIGUE_1_ID, "Ligue 1", "https://media.api-sports.io/football/leagues/61.png"));
        list.add(new CompetitionInfo(MLS_ID, "MLS", "https://media.api-sports.io/football/leagues/253.png"));
        list.add(new CompetitionInfo(WORLD_CUP_ID, "World Cup", "https://media.api-sports.io/football/leagues/1.png"));
        ALLOWED_COMPETITIONS = Collections.unmodifiableList(list);
    }

    /** Fuseau utilisé pour écrire MatchTime lors de l'export vers la structure JSON existante. */
    public static final String JSON_EXPORT_TIME_ZONE = "Europe/London";

    /** Limite journalière supposée (formule gratuite) tant que l'API n'a pas indiqué la valeur réelle. */
    public static final int DAILY_REQUEST_LIMIT_ASSUMED = 100;

    /** Requêtes gardées pour les actions manuelles (tirer pour actualiser). */
    public static final int DAILY_REQUEST_RESERVE = 6;

    public static boolean isTracked(Integer leagueId) {
        if (leagueId == null) {
            return false;
        }
        for (int id : TRACKED_LEAGUE_IDS) {
            if (id == leagueId) {
                return true;
            }
        }
        return false;
    }
}
