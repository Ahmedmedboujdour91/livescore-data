package com.livescore.app.api;

import android.util.Log;

import com.google.gson.JsonElement;

import java.util.Locale;

/**
 * Classe le champ "errors" d'une réponse API-Football (HTTP 200 possible avec erreur : clé invalide, quota, plan).
 * La classification se base sur le texte des messages : heuristique à confirmer sur de vraies réponses.
 */
final class ApiErrorInterpreter {

    private static final String TAG = "LiveScore/Api";

    private ApiErrorInterpreter() {
    }

    /** @return null si aucune erreur. */
    static ApiException interpret(JsonElement errors) {
        if (errors == null || errors.isJsonNull()) {
            return null;
        }
        if (errors.isJsonArray() && errors.getAsJsonArray().size() == 0) {
            return null;
        }
        if (errors.isJsonObject() && errors.getAsJsonObject().size() == 0) {
            return null;
        }
        String text = errors.toString();
        String t = text.toLowerCase(Locale.ROOT);
        Log.e(TAG, "Erreur renvoyée par l'API : " + text);
        if (t.contains("plan")) {
            return new ApiException(ApiException.Kind.PLAN_RESTRICTED, text);
        }
        if (t.contains("ratelimit") || t.contains("rate limit") || t.contains("request") || t.contains("limit")) {
            return new ApiException(ApiException.Kind.RATE_LIMIT, text);
        }
        if (t.contains("token") || t.contains("key") || t.contains("access") || t.contains("suspend")) {
            return new ApiException(ApiException.Kind.INVALID_KEY, text);
        }
        return new ApiException(ApiException.Kind.API_ERROR, text);
    }
}
