package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Tables[] */
public class CompetitionTable {
    @SerializedName("CompetitionName") public String competitionName;
    @SerializedName("CountryName") public String countryName;
    @SerializedName("CountryFlag") public String countryFlag;
    @SerializedName("Teams") public List<TeamStanding> teams;
}
