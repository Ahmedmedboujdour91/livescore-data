package com.livescore.app.api;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Modèles de réponse SportAPI.ai et API-Football v3. */
public final class ApiFootballModels {

    private ApiFootballModels() {
    }

    public static class SportApiResponse {
        public boolean success;
        public String date;
        public List<SportApiFixture> data;
    }

    public static class SportApiFixture {
        public Long id;
        public String league_name;
        public Integer league_id;
        public String league_logo;
        public String league_geo;
        public String league_zone;
        public String home_team;
        public String away_team;
        public String home_logo;
        public String away_logo;
        public Integer home_score;
        public Integer away_score;
        public String status;
        public String time;
        public Long timestamp;
    }

    public static class Envelope<T> {
        public JsonElement errors;
        public Integer results;
        public List<T> response;
    }

    public static class ApiFixture {
        public FixtureInfo fixture;
        public League league;
        public Teams teams;
        public Goals goals;
        public Score score;
        public List<ApiEvent> events;
    }

    public static class FixtureInfo {
        public Long id;
        public String date;
        public Long timestamp;
        public Status status;
    }

    public static class Status {
        @SerializedName("long") public String longName;
        @SerializedName("short") public String shortName;
        public Integer elapsed;
    }

    public static class League {
        public Integer id;
        public String name;
        public String country;
        public String logo;
        public String flag;
        public Integer season;
        public String round;
    }

    public static class TeamRef {
        public Integer id;
        public String name;
        public String logo;
    }

    public static class Teams {
        public TeamRef home;
        public TeamRef away;
    }

    public static class Goals {
        public Integer home;
        public Integer away;
    }

    public static class Score {
        public Goals halftime;
        public Goals fulltime;
        public Goals extratime;
        public Goals penalty;
    }

    public static class ApiEvent {
        public EventTime time;
        public TeamRef team;
        public PersonRef player;
        public PersonRef assist;
        public String type;
        public String detail;
        public String comments;
    }

    public static class EventTime {
        public Integer elapsed;
        public Integer extra;
    }

    public static class PersonRef {
        public Integer id;
        public String name;
    }
}
