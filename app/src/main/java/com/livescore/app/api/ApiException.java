package com.livescore.app.api;

/** Erreur d'accès à l'API, classée pour permettre un message clair et une stratégie de nouvelle tentative. */
public class ApiException extends Exception {

    public enum Kind {
        NO_NETWORK, TIMEOUT, HTTP_ERROR, INVALID_KEY, RATE_LIMIT, PLAN_RESTRICTED,
        INVALID_JSON, API_ERROR, QUOTA_RESERVED
    }

    public final Kind kind;
    public final int httpCode;

    public ApiException(Kind kind, String message, int httpCode) {
        super(message);
        this.kind = kind;
        this.httpCode = httpCode;
    }

    public ApiException(Kind kind, String message) {
        this(kind, message, 0);
    }

    /** Vrai si une nouvelle tentative plus tard a du sens. */
    public boolean isRetryable() {
        return kind == Kind.NO_NETWORK || kind == Kind.TIMEOUT || (kind == Kind.HTTP_ERROR && httpCode >= 500);
    }
}
