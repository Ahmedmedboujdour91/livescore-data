package com.livescore.app.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FixtureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<FixtureEntity> fixtures);

    @Query("SELECT * FROM fixtures WHERE fixtureId IN (:ids)")
    List<FixtureEntity> getByIds(List<Long> ids);

    @Query("SELECT * FROM fixtures WHERE statusShort IN (:statuses)")
    List<FixtureEntity> getByStatuses(List<String> statuses);

    @Query("SELECT * FROM fixtures WHERE statusShort IN (:statuses) "
            + "ORDER BY leagueCountry, leagueName, leagueId, kickoffEpoch")
    LiveData<List<FixtureEntity>> observeByStatuses(List<String> statuses);

    @Query("SELECT * FROM fixtures WHERE kickoffEpoch >= :fromEpoch AND kickoffEpoch < :toEpoch "
            + "ORDER BY leagueCountry, leagueName, leagueId, kickoffEpoch")
    LiveData<List<FixtureEntity>> observeBetween(long fromEpoch, long toEpoch);

    @Query("SELECT * FROM fixtures WHERE statusShort IN ('FT','AET','PEN') "
            + "ORDER BY kickoffEpoch DESC, leagueId LIMIT :limit")
    LiveData<List<FixtureEntity>> observeFinished(int limit);

    @Query("SELECT * FROM fixtures WHERE fixtureId IN (:ids) OR homeTeamId IN (:teamIds) OR awayTeamId IN (:teamIds) "
            + "ORDER BY kickoffEpoch DESC")
    LiveData<List<FixtureEntity>> observeFavorites(List<Long> ids, List<Integer> teamIds);

    @Query("SELECT * FROM fixtures ORDER BY kickoffEpoch DESC")
    LiveData<List<FixtureEntity>> observeAll();

    /** Au moins un match en cours ou sur le point de commencer ? */
    @Query("SELECT COUNT(*) FROM fixtures WHERE statusShort IN (:liveCodes) "
            + "OR (statusShort IN ('NS','TBD') AND kickoffEpoch BETWEEN :fromEpoch AND :toEpoch)")
    int countLiveOrImminent(List<String> liveCodes, long fromEpoch, long toEpoch);
}
