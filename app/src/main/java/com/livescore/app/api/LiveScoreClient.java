package com.livescore.app.api;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.livescore.app.api.ApiFootballModels.SportApiFixture;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Client HTTP complémentaire pour récupérer des données depuis LiveScore.com */
public class LiveScoreClient {

    private static final String TAG = "LiveScore/LiveScoreClient";
    private static final String DEFAULT_LIVESCORE_API_URL = "https://prod-public-api.livescore.com/v1/api/app/live/soccer/";

    private final Context appContext;
    private final OkHttpClient http;
    private final Gson gson = new Gson();
    private String baseUrl = DEFAULT_LIVESCORE_API_URL;

    public LiveScoreClient(Context context) {
        this.appContext = context != null ? context.getApplicationContext() : null;
        this.http = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    public void setBaseUrl(String url) {
        if (url != null && !url.trim().isEmpty()) {
            this.baseUrl = url.endsWith("/") ? url : url + "/";
        }
    }

    public List<SportApiFixture> fetchLiveFixtures(boolean userInitiated) throws ApiException {
        if (!isOnline()) {
            throw new ApiException(ApiException.Kind.NO_NETWORK, "Pas de connexion Internet");
        }
        Request request = new Request.Builder()
                .url(baseUrl)
                .header("Accept", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new ApiException(ApiException.Kind.API_ERROR, "Erreur LiveScore HTTP " + response.code(), response.code());
            }
            ResponseBody body = response.body();
            if (body == null) {
                return Collections.emptyList();
            }
            String jsonStr = body.string();
            if (jsonStr.trim().isEmpty()) {
                return Collections.emptyList();
            }

            try {
                Type listType = new TypeToken<List<SportApiFixture>>() {}.getType();
                List<SportApiFixture> list = gson.fromJson(jsonStr, listType);
                if (list != null) {
                    return list;
                }
            } catch (Exception ignored) {}

            try {
                ApiFootballModels.SportApiResponse res = gson.fromJson(jsonStr, ApiFootballModels.SportApiResponse.class);
                if (res != null && res.data != null) {
                    return res.data;
                }
            } catch (Exception ignored) {}

            Log.i(TAG, "Données LiveScore.com récupérées avec succès (" + jsonStr.length() + " caractères)");
            return Collections.emptyList();
        } catch (IOException e) {
            Log.e(TAG, "Erreur réseau LiveScoreClient", e);
            throw new ApiException(ApiException.Kind.NO_NETWORK, "Erreur réseau LiveScore : " + e.getMessage());
        }
    }

    private boolean isOnline() {
        if (appContext == null) return true;
        ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return true;
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(network);
        return nc != null && (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }
}
