package com.livescore.app.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.gson.JsonParser;

import org.junit.Test;

public class ApiErrorInterpreterTest {

    private static ApiException.Kind kind(String json) {
        ApiException e = ApiErrorInterpreter.interpret(JsonParser.parseString(json));
        return e == null ? null : e.kind;
    }

    @Test
    public void noErrors() {
        assertNull(kind("[]"));
        assertNull(kind("{}"));
    }

    @Test
    public void classifiesErrors() {
        assertEquals(ApiException.Kind.PLAN_RESTRICTED,
                kind("{\"plan\":\"Free plans do not have access to this date, try from 2021-01-01 to 2023-12-31.\"}"));
        assertEquals(ApiException.Kind.RATE_LIMIT,
                kind("{\"requests\":\"You have reached the request limit for the day.\"}"));
        assertEquals(ApiException.Kind.INVALID_KEY,
                kind("{\"token\":\"Error/Missing application key.\"}"));
        assertEquals(ApiException.Kind.API_ERROR, kind("{\"bug\":\"Something went wrong\"}"));
    }
}
