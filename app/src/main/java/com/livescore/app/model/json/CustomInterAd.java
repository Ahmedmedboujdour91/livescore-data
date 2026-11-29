package com.livescore.app.model.json;

import com.google.gson.annotations.SerializedName;

/** CustomInterAds[] */
public class CustomInterAd {
    @SerializedName("ShowImageOrVideo") public Integer showImageOrVideo;
    @SerializedName("InterstitialImageLink") public String interstitialImageLink;
    @SerializedName("InterstitialVideoLink") public String interstitialVideoLink;
    @SerializedName("InterstitialQrImageForTv") public String interstitialQrImageForTv;
}
