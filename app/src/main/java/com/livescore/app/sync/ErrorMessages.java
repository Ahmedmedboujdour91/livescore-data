package com.livescore.app.sync;

import android.content.Context;

import com.livescore.app.R;
import com.livescore.app.api.ApiException;

/** Messages d'erreur lisibles (français) pour chaque type d'erreur d'API. */
public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static String text(Context ctx, ApiException e) {
        switch (e.kind) {
            case NO_NETWORK:
                return ctx.getString(R.string.error_no_network);
            case TIMEOUT:
                return ctx.getString(R.string.error_timeout);
            case HTTP_ERROR:
                return ctx.getString(R.string.error_http, e.httpCode);
            case INVALID_KEY:
                return ctx.getString(R.string.error_invalid_key);
            case RATE_LIMIT:
                return ctx.getString(R.string.error_rate_limit);
            case PLAN_RESTRICTED:
                return ctx.getString(R.string.error_plan);
            case INVALID_JSON:
                return ctx.getString(R.string.error_invalid_json);
            case QUOTA_RESERVED:
                return ctx.getString(R.string.error_quota_reserved);
            default:
                return ctx.getString(R.string.error_api);
        }
    }
}
