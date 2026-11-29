package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Racine du JSON existant. */
public class LiveScoreRoot {
    @SerializedName("Tables") public List<CompetitionTable> tables;
    @SerializedName("PlayerConfig") public PlayerConfig playerConfig;
    @SerializedName("CustomInterAds") public List<CustomInterAd> customInterAds;
    @SerializedName("FootballFixtures") public List<CountryFixtures> footballFixtures;
}
