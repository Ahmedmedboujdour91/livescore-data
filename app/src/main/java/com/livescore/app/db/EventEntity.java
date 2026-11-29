package com.livescore.app.db;

import androidx.room.Entity;
import androidx.room.Index;

/** Événement d'un match (but, carton, remplacement, VAR...). Position = rang dans la liste renvoyée par l'API. */
@Entity(tableName = "events", primaryKeys = {"fixtureId", "position"}, indices = {@Index("fixtureId")})
public class EventEntity {
    public long fixtureId;
    public int position;
    public Integer minute;
    public Integer extra;
    public int teamId;
    public String teamName;
    public Integer playerId;
    public String playerName;
    public String assistName;
    /** Goal, Card, subst, Var. */
    public String type;
    /** Normal Goal, Own Goal, Penalty, Missed Penalty, Yellow Card, Red Card, Substitution 1... */
    public String detail;
    public String comments;
}
