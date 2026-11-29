package com.livescore.app.api;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.livescore.app.BuildConfig;
import com.livescore.app.api.ApiFootballModels.ApiFixture;
import com.livescore.app.api.ApiFootballModels.Envelope;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/** Client HTTP bloquant pour API-Football v3 : à appeler hors du thread principal. */
public class ApiFootballClient {

    private static final String TAG = "LiveScore/Api";
    private static final int MAX_ATTEMPTS = 3;
    private static final Type FIXTURES_TYPE = new TypeToken<Envelope<ApiFixture>>() { }.getType();

    private final Context appContext;
    private final QuotaManager quota;
    private final OkHttpClient http;
    private final Gson gson = new Gson();

    public ApiFootballClient(Context context, QuotaManager quota) {
        this.appContext = context.getApplicationContext();
        this.quota = quota;
        this.http = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    public List<ApiFixture> fixturesByDate(String date, String timeZoneId, boolean userInitiated) throws ApiException {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("date", date);
        p.put("timezone", timeZoneId);
        return get("fixtures", p, userInitiated);
    }

    public List<ApiFixture> fixturesLive(boolean userInitiated) throws ApiException {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("live", "all");
        return get("fixtures", p, userInitiated);
    }

    /** 20 identifiants maximum par requête (limite de l'API). */
    public List<ApiFixture> fixturesByIds(List<Long> ids, boolean userInitiated) throws ApiException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size() && i < 20; i++) {
            if (i > 0) {
                sb.append('-');
            }
            sb.append(ids.get(i));
        }
        Map<String, String> p = new LinkedHashMap<>();
        p.put("ids", sb.toString());
        return get("fixtures", p, userInitiated);
    }

    private List<ApiFixture> get(String endpoint, Map<String, String> params, boolean userInitiated)
            throws ApiException {
        String key = BuildConfig.API_FOOTBALL_KEY;
        if (key == null || key.trim().isEmpty()) {
            Log.e(TAG, "Clé API absente : renseignez API_FOOTBALL_KEY dans local.properties");
            throw new ApiException(ApiException.Kind.INVALID_KEY, "Clé API absente");
        }
        if (!isOnline()) {
            Log.w(TAG, "Pas de connexion Internet : requête " + endpoint + " ignorée");
            throw new ApiException(ApiException.Kind.NO_NETWORK, "Pas de connexion Internet");
        }
        if (!quota.canRequest(userInitiated)) {
            throw new ApiException(ApiException.Kind.QUOTA_RESERVED, "Budget de requêtes insuffisant");
        }
        HttpUrl base = HttpUrl.parse(BuildConfig.API_FOOTBALL_BASE_URL + endpoint);
        if (base == null) {
            throw new ApiException(ApiException.Kind.API_ERROR, "URL de base invalide");
        }
        HttpUrl.Builder url = base.newBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            url.addQueryParameter(e.getKey(), e.getValue());
        }
        Request request = new Request.Builder()
                .url(url.build())
                .header("x-apisports-key", key.trim())
                .header("Accept", "application/json")
                .build();

        ApiException last = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return execute(request, endpoint, params);
            } catch (ApiException e) {
                last = e;
                if (!e.isRetryable() || attempt == MAX_ATTEMPTS) {
                    throw e;
                }
                Log.w(TAG, "Tentative " + attempt + "/" + MAX_ATTEMPTS + " échouée (" + e.kind + "), nouvel essai");
                try {
                    Thread.sleep(1000L * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
        throw last;
    }

    private List<ApiFixture> execute(Request request, String endpoint, Map<String, String> params)
            throws ApiException {
        try (Response response = http.newCall(request).execute()) {
            quota.recordRequest();
            quota.updateFromHeaders(
                    parseInt(response.header("x-ratelimit-requests-remaining")),
                    parseInt(response.header("X-RateLimit-Remaining")));
            int code = response.code();
            Log.i(TAG, "GET " + endpoint + " " + params + " -> HTTP " + code);
            if (code == 429) {
                throw new ApiException(ApiException.Kind.RATE_LIMIT, "HTTP 429", code);
            }
            if (code == 401 || code == 403) {
                throw new ApiException(ApiException.Kind.INVALID_KEY, "HTTP " + code, code);
            }
            if (!response.isSuccessful()) {
                throw new ApiException(ApiException.Kind.HTTP_ERROR, "HTTP " + code, code);
            }
            ResponseBody body = response.body();
            String text = body == null ? "" : body.string();
            return parse(text);
        } catch (SocketTimeoutException e) {
            throw new ApiException(ApiException.Kind.TIMEOUT, "Délai dépassé");
        } catch (IOException e) {
            throw new ApiException(ApiException.Kind.NO_NETWORK, "Erreur réseau : " + e.getMessage());
        }
    }

    private List<ApiFixture> parse(String text) throws ApiException {
        Envelope<ApiFixture> env;
        try {
            env = gson.fromJson(text, FIXTURES_TYPE);
        } catch (JsonParseException e) {
            Log.e(TAG, "JSON invalide : " + e.getMessage());
            throw new ApiException(ApiException.Kind.INVALID_JSON, "JSON invalide");
        }
        if (env == null) {
            throw new ApiException(ApiException.Kind.INVALID_JSON, "Réponse vide");
        }
        ApiException err = ApiErrorInterpreter.interpret(env.errors);
        if (err != null) {
            throw err;
        }
        return env.response == null ? new ArrayList<ApiFixture>() : env.response;
    }

    private static Integer parseInt(String s) {
        if (s == null) {
            return null;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return true;
        }
        Network n = cm.getActiveNetwork();
        if (n == null) {
            return false;
        }
        NetworkCapabilities caps = cm.getNetworkCapabilities(n);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
