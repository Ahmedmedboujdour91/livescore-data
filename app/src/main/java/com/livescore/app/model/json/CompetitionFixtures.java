package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** FootballFixtures[].Competitions[] */
public class CompetitionFixtures {
    @SerializedName("CompetitionName") public String competitionName;
    @SerializedName("Fixtures") public List<FixtureItem> fixtures;
}
