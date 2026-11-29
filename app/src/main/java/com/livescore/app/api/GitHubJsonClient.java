package com.livescore.app.api;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.livescore.app.api.ApiFootballModels.SportApiFixture;
import com.livescore.app.api.ApiFootballModels.SportApiResponse;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Client HTTP pour télécharger les fichiers JSON SportAPI.ai hébergés sur GitHub. */
public class GitHubJsonClient {

    private static final String TAG = "LiveScore/GitHubClient";

    private static final String DEFAULT_BASE_URL = "https://raw.githubusercontent.com/Ahmedmedboujdour91/livescore-data/main/data/fixtures/";

    private final Context appContext;
    private final OkHttpClient http;
    private final Gson gson = new Gson();

    private String baseUrl = DEFAULT_BASE_URL;

    public GitHubJsonClient(Context context) {
        this.appContext = context.getApplicationContext();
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

    public List<SportApiFixture> fetchToday(boolean userInitiated) throws ApiException {
        return fetchJson("today.json");
    }

    public List<SportApiFixture> fetchTomorrow(boolean userInitiated) throws ApiException {
        return fetchJson("tomorrow.json");
    }

    public List<SportApiFixture> fetchLive(boolean userInitiated) throws ApiException {
        return fetchJson("live.json");
    }

    public List<SportApiFixture> fetchByIds(List<Long> ids, boolean userInitiated) throws ApiException {
        return fetchLive(userInitiated);
    }

    private List<SportApiFixture> fetchJson(String fileName) throws ApiException {
        if (!isOnline()) {
            Log.w(TAG, "Pas de connexion Internet pour " + fileName);
            throw new ApiException(ApiException.Kind.NO_NETWORK, "Pas de connexion Internet");
        }
        String url = baseUrl + fileName;
        Log.i(TAG, "Requête HTTP URL demandée : " + url);

        Request request = new Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build();

        try (Response response = http.newCall(request).execute()) {
            int code = response.code();
            String contentType = response.header("Content-Type");
            Log.i(TAG, "Réponse HTTP reçue pour " + fileName + " -> Code: " + code + ", Content-Type: " + contentType);

            if (!response.isSuccessful()) {
                Log.e(TAG, "Erreur HTTP GitHub : code " + code + " pour " + url);
                throw new ApiException(ApiException.Kind.API_ERROR, "Erreur GitHub HTTP " + code, code);
            }

            ResponseBody body = response.body();
            if (body == null) {
                Log.w(TAG, "Corps de réponse vide (body null) pour " + fileName);
                return Collections.emptyList();
            }

            String jsonStr = body.string();
            int length = jsonStr.length();
            String snippet = length > 500 ? jsonStr.substring(0, 500) + "..." : jsonStr;
            Log.i(TAG, "Contenu brut reçu (" + length + " caractères) pour " + fileName + " :\n" + snippet);

            if (jsonStr.trim().isEmpty()) {
                Log.w(TAG, "Le fichier JSON est vide : " + fileName);
                return Collections.emptyList();
            }

            String trimmed = jsonStr.trim().toLowerCase();
            if (trimmed.startsWith("<!doctype html>") || trimmed.startsWith("<html>")) {
                Log.e(TAG, "ERREUR : Page HTML reçue (erreur 404 GitHub) au lieu d'un JSON pour " + fileName);
                throw new ApiException(ApiException.Kind.INVALID_JSON, "Page HTML reçue au lieu d'un JSON");
            }

            // 1. SportApiResponse (success, date, data)
            try {
                SportApiResponse res = gson.fromJson(jsonStr, SportApiResponse.class);
                if (res != null && res.data != null) {
                    Log.i(TAG, "Parsing réussi (SportApiResponse) pour " + fileName + " : " + res.data.size() + " match(s).");
                    return res.data;
                }
            } catch (Exception ignored) {}

            // 2. List<SportApiFixture> directe
            try {
                Type listType = new TypeToken<List<SportApiFixture>>() {}.getType();
                List<SportApiFixture> list = gson.fromJson(jsonStr, listType);
                if (list != null) {
                    Log.i(TAG, "Parsing réussi (List<SportApiFixture>) pour " + fileName + " : " + list.size() + " match(s).");
                    return list;
                }
            } catch (JsonSyntaxException e) {
                Log.e(TAG, "ERREUR DE PARSING JSON pour " + fileName, e);
                throw new ApiException(ApiException.Kind.INVALID_JSON, "JSON illisible : " + e.getMessage());
            }

            return Collections.emptyList();

        } catch (IOException e) {
            Log.e(TAG, "Erreur réseau IOException lors du fetch de " + fileName, e);
            throw new ApiException(ApiException.Kind.NO_NETWORK, "Erreur réseau : " + e.getMessage());
        }
    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(network);
        return nc != null && (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }
}
