package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

/** PlayerConfig (attention : la clé "PlayericonUrl" a bien un « i » minuscule dans le JSON d'origine). */
public class PlayerConfig {
    @SerializedName("ShowTables") public Boolean showTables;
    @SerializedName("ShowUpdate") public Boolean showUpdate;
    @SerializedName("ShowFixtures") public Boolean showFixtures;
    @SerializedName("ShowTvChannels") public Boolean showTvChannels;
    @SerializedName("ShowLiveMatches") public Boolean showLiveMatches;
    @SerializedName("ShowCustomInterAds") public Boolean showCustomInterAds;
    @SerializedName("PlayInExternalPlayer") public Boolean playInExternalPlayer;
    @SerializedName("ClickCount") public Integer clickCount;
    @SerializedName("PlayerName") public String playerName;
    @SerializedName("PlayerPackage") public String playerPackage;
    @SerializedName("PlayericonUrl") public String playericonUrl;
    @SerializedName("UpdatePackage") public String updatePackage;
    @SerializedName("UpdateVersion") public Integer updateVersion;
}
