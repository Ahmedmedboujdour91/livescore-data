package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

/** Tables[].Teams[] */
public class TeamStanding {
    @SerializedName("Position") public Integer position;
    @SerializedName("TeamName") public String teamName;
    @SerializedName("TeamLogo") public String teamLogo;
    @SerializedName("Played") public Integer played;
    @SerializedName("Wins") public Integer wins;
    @SerializedName("Draws") public Integer draws;
    @SerializedName("Losses") public Integer losses;
    @SerializedName("GoalsFor") public Integer goalsFor;
    @SerializedName("GoalsAgainst") public Integer goalsAgainst;
    @SerializedName("GoalDifference") public Integer goalDifference;
    @SerializedName("Points") public Integer points;
    @SerializedName("Form") public String form;
}
