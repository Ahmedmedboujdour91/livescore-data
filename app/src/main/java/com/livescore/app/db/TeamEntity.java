package com.livescore.app.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "teams")
public class TeamEntity {
    @PrimaryKey
    public int teamId;
    public String name;
    public String logo;
}
