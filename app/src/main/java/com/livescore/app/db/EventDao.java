package com.livescore.app.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface EventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<EventEntity> events);

    @Query("DELETE FROM events WHERE fixtureId = :fixtureId")
    void deleteFor(long fixtureId);

    @Query("SELECT * FROM events WHERE fixtureId = :fixtureId ORDER BY position")
    LiveData<List<EventEntity>> observe(long fixtureId);
}
