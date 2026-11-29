package com.livescore.app.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "leagues")
public class LeagueEntity {
    @PrimaryKey
    public int leagueId;
    public String name;
    public String country;
    public String logo;
    public String flag;
}
