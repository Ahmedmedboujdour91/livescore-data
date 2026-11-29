package com.livescore.app.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

public class LiveScoreClientTest {

    private MockWebServer server;
    private LiveScoreClient client;

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new LiveScoreClient(null);
        client.setBaseUrl(server.url("/").toString());
    }

    @After
    public void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    public void testHttpRequestAndHeaders() throws Exception {
        server.enqueue(new MockResponse().setBody("{\"success\":true}").setResponseCode(200));

        client.fetchLiveFixtures(false);

        RecordedRequest request = server.takeRequest();
        assertEquals("GET", request.getMethod());
        assertEquals("application/json", request.getHeader("Accept"));
        assertNotNull(request.getHeader("User-Agent"));
    }

    @Test
    public void testHttpErrorHandling() {
        server.enqueue(new MockResponse().setResponseCode(404));

        try {
            client.fetchLiveFixtures(false);
            fail("Expected ApiException");
        } catch (ApiException e) {
            assertEquals(ApiException.Kind.API_ERROR, e.kind);
            assertEquals(404, e.httpCode);
        }
    }

    @Test
    public void testHttpServerError() {
        server.enqueue(new MockResponse().setResponseCode(500));

        try {
            client.fetchLiveFixtures(false);
            fail("Expected ApiException");
        } catch (ApiException e) {
            assertEquals(ApiException.Kind.API_ERROR, e.kind);
            assertEquals(500, e.httpCode);
        }
    }

    @Test
    public void testJsonParsingList() throws Exception {
        String json = "[{\"id\":123, \"home_team\":\"Team A\", \"away_team\":\"Team B\", \"status\":\"1H\"}]";
        server.enqueue(new MockResponse().setBody(json).setResponseCode(200));

        var fixtures = client.fetchLiveFixtures(false);
        assertNotNull(fixtures);
        assertEquals(1, fixtures.size());
        assertEquals(Long.valueOf(123), fixtures.get(0).id);
        assertEquals("Team A", fixtures.get(0).home_team);
    }
}
