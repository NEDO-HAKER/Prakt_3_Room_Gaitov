package com.example.prakt_3_room_gaitov

import androidx.room.*

@Dao
interface StatisticDao {
    @Insert(entity = StatisticDbEntity::class)
    suspend fun insertNewStatisticData(statistic: StatisticDbEntity)

    @Query("SELECT statistic.id, result_name, difficulty_name, mistakes, points, statistic.nick FROM statistic " +
            "INNER JOIN results ON statistic.result_id = results.id " +
            "INNER JOIN difficulty_levels ON statistic.difficult_id = difficulty_levels.id")
    suspend fun getAllStatisticData(): List<StatisticInfoTuple>

    @Query("DELETE FROM statistic WHERE id = :statisticId")
    suspend fun deleteStatisticDataById(statisticId: Long)
}