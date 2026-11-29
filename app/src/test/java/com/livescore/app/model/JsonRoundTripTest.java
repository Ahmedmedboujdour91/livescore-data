package com.livescore.app.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.livescore.app.model.json.JsonModelParser;
import com.livescore.app.model.json.LiveScoreRoot;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Garantit que le modèle Java relit puis réécrit le JSON existant sans perdre ni renommer aucun champ. */
public class JsonRoundTripTest {

    private static String asset() throws Exception {
        return new String(Files.readAllBytes(Paths.get("src/main/assets/livescore.json")), StandardCharsets.UTF_8);
    }

    @Test
    public void parsesExpectedStructure() throws Exception {
        LiveScoreRoot root = JsonModelParser.parse(asset());
        assertNotNull(root.playerConfig);
        assertEquals("org.firetube.mediastream", root.playerConfig.playerPackage);
        assertNotNull(root.playerConfig.playericonUrl);
        assertTrue(root.tables.size() > 0);
        assertTrue(root.footballFixtures.size() > 0);
        assertTrue(root.customInterAds.size() > 0);
    }

    @Test
    public void roundTripKeepsEveryProperty() throws Exception {
        String original = asset();
        LiveScoreRoot root = JsonModelParser.parse(original);
        JsonElement before = JsonParser.parseString(original);
        JsonElement after = JsonParser.parseString(JsonModelParser.toJson(root));
        assertEquals(before, after);
    }
}
