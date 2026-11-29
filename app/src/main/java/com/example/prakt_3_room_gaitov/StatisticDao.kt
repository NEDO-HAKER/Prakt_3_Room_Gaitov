package com.example.prakt_3_room_gaitov

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface StatisticDao {

    @Query(
        """
        SELECT s.id AS id,
               s.result_id AS result_id,
               s.difficult_id AS difficult_id,
               r.result_name AS result_name,
               d.difficulty_name AS difficulty_name,
               s.mistakes AS mistakes,
               s.points AS points,
               s.nick AS nick,
               s.suspect AS suspect
        FROM statistic s
        JOIN results r ON s.result_id = r.id
        JOIN difficulty_levels d ON s.difficult_id = d.id
        """
    )
    suspend fun getAllStatisticData(): List<StatisticInfoTuple>

    @Insert
    suspend fun insertNewStatisticData(statisticDbEntity: StatisticDbEntity)

    @Query("DELETE FROM statistic WHERE id = :id")
    suspend fun deleteStatisticDataById(id: Long)

    @Update
    suspend fun updateStatisticData(statistic: StatisticDbEntity)
}