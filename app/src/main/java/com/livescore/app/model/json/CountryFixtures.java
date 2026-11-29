package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** FootballFixtures[] */
public class CountryFixtures {
    @SerializedName("CountryName") public String countryName;
    @SerializedName("CountryFlag") public String countryFlag;
    @SerializedName("Competitions") public List<CompetitionFixtures> competitions;
}
