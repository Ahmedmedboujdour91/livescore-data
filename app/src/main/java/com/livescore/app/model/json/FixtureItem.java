package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

/** FootballFixtures[].Competitions[].Fixtures[] */
public class FixtureItem {
    @SerializedName("HomeTeam") public String homeTeam;
    @SerializedName("AwayTeam") public String awayTeam;
    @SerializedName("HomeTeamLogo") public String homeTeamLogo;
    @SerializedName("AwayTeamLogo") public String awayTeamLogo;
    @SerializedName("MatchTime") public String matchTime;
    @SerializedName("Status") public String status;
}
