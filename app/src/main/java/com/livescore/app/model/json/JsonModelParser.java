package com.livescore.app.model.json;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** Lecture et écriture du JSON existant (les noms de propriétés sont portés par @SerializedName). */
public final class JsonModelParser {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private JsonModelParser() {
    }

    public static LiveScoreRoot parse(String json) throws JsonParseException {
        if (json == null) {
            throw new JsonParseException("JSON nul");
        }
        if (!json.isEmpty() && json.charAt(0) == '﻿') {
            json = json.substring(1);
        }
        LiveScoreRoot root = GSON.fromJson(json, LiveScoreRoot.class);
        if (root == null) {
            throw new JsonParseException("JSON vide");
        }
        return root;
    }

    public static LiveScoreRoot parse(Reader reader) throws JsonParseException, IOException {
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[8192];
        int n;
        while ((n = reader.read(buf)) != -1) {
            sb.append(buf, 0, n);
        }
        return parse(sb.toString());
    }

    public static LiveScoreRoot loadFromAssets(Context context, String assetName) throws IOException {
        try (InputStream in = context.getAssets().open(assetName);
             Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return parse(reader);
        }
    }

    public static String toJson(Object model) {
        return GSON.toJson(model);
    }
}
