package com.livescore.app.db;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Objects;

/** Match en cache. Clé primaire = identifiant API : un match mis à jour remplace sa ligne (pas de doublon). */
@Entity(tableName = "fixtures", indices = {@Index("kickoffEpoch"), @Index("statusShort")})
public class FixtureEntity {

    @PrimaryKey
    public long fixtureId;

    public int leagueId;
    public String leagueName;
    public String leagueCountry;
    public String leagueLogo;
    public String leagueFlag;
    public String leagueRound;

    public int homeTeamId;
    public String homeTeamName;
    public String homeTeamLogo;
    public int awayTeamId;
    public String awayTeamName;
    public String awayTeamLogo;

    /** Début du match, secondes epoch UTC. */
    public long kickoffEpoch;

    public String statusShort;
    public String statusLong;
    public Integer elapsed;

    public Integer homeGoals;
    public Integer awayGoals;
    public Integer htHome;
    public Integer htAway;
    public Integer ftHome;
    public Integer ftAway;
    public Integer etHome;
    public Integer etAway;
    public Integer penHome;
    public Integer penAway;

    public long lastUpdated;

    /** Représentation du contenu (sans lastUpdated) pour détecter les changements réels. */
    public String contentKey() {
        return fixtureId + "|" + leagueId + "|" + leagueName + "|" + leagueCountry + "|" + leagueLogo + "|"
                + leagueFlag + "|" + leagueRound + "|" + homeTeamId + "|" + homeTeamName + "|" + homeTeamLogo
                + "|" + awayTeamId + "|" + awayTeamName + "|" + awayTeamLogo + "|" + kickoffEpoch + "|"
                + statusShort + "|" + statusLong + "|" + elapsed + "|" + homeGoals + "|" + awayGoals + "|"
                + htHome + "|" + htAway + "|" + ftHome + "|" + ftAway + "|" + etHome + "|" + etAway + "|"
                + penHome + "|" + penAway;
    }

    /** Conserve les anciennes valeurs quand la nouvelle réponse ne fournit pas l'information. */
    public void mergeFrom(FixtureEntity old) {
        if (old == null) {
            return;
        }
        leagueLogo = firstNonNull(leagueLogo, old.leagueLogo);
        leagueFlag = firstNonNull(leagueFlag, old.leagueFlag);
        leagueRound = firstNonNull(leagueRound, old.leagueRound);
        homeTeamLogo = firstNonNull(homeTeamLogo, old.homeTeamLogo);
        awayTeamLogo = firstNonNull(awayTeamLogo, old.awayTeamLogo);
        statusLong = firstNonNull(statusLong, old.statusLong);
        elapsed = firstNonNull(elapsed, old.elapsed);
        homeGoals = firstNonNull(homeGoals, old.homeGoals);
        awayGoals = firstNonNull(awayGoals, old.awayGoals);
        htHome = firstNonNull(htHome, old.htHome);
        htAway = firstNonNull(htAway, old.htAway);
        ftHome = firstNonNull(ftHome, old.ftHome);
        ftAway = firstNonNull(ftAway, old.ftAway);
        etHome = firstNonNull(etHome, old.etHome);
        etAway = firstNonNull(etAway, old.etAway);
        penHome = firstNonNull(penHome, old.penHome);
        penAway = firstNonNull(penAway, old.penAway);
    }

    private static <T> T firstNonNull(T a, T b) {
        return a != null ? a : b;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof FixtureEntity && Objects.equals(contentKey(), ((FixtureEntity) o).contentKey());
    }

    @Override
    public int hashCode() {
        return Long.hashCode(fixtureId);
    }
}
