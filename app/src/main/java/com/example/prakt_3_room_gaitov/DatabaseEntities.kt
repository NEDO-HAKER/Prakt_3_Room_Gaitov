package com.example.prakt_3_room_gaitov

import androidx.room.*

@Entity(tableName = "difficulty_levels")
data class DifficultyLevelsDbEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "difficulty_name") val difficultyName: String
)

@Entity(tableName = "results")
data class ResultsDbEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "result_name") val resultName: String
)

@Entity(
    tableName = "statistic",
    indices = [Index("id")],
    foreignKeys = [
        ForeignKey(entity = ResultsDbEntity::class, parentColumns = ["id"], childColumns = ["result_id"]),
        ForeignKey(entity = DifficultyLevelsDbEntity::class, parentColumns = ["id"], childColumns = ["difficult_id"])
    ]
)
data class StatisticDbEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "result_id") val resultId: Long,
    @ColumnInfo(name = "difficult_id") val difficultId: Long,
    val mistakes: Long,
    val points: Long,
    @ColumnInfo(name = "nick") val nick: String,
    val suspect: String = ""  // <-- ДОБАВЛЕНО
)

data class StatisticInfoTuple(
    val id: Long,
    @ColumnInfo(name = "result_id") val resultId: Long,        // <-- ДОБАВЛЕНО
    @ColumnInfo(name = "difficult_id") val difficultId: Long,  // <-- ДОБАВЛЕНО
    @ColumnInfo(name = "result_name") val result: String,
    @ColumnInfo(name = "difficulty_name") val difficult: String,
    val mistakes: Long,
    val points: Long,
    @ColumnInfo(name = "nick") val nick: String,
    val suspect: String  // <-- ДОБАВЛЕНО
)

data class Statistic(
    val resultId: Long,
    val difficultId: Long,
    val mistakes: Long,
    val points: Long,
    val nick: String,
    val suspect: String = ""
) {
    fun toStatisticDbEntity(): StatisticDbEntity = StatisticDbEntity(
        resultId = resultId,
        difficultId = difficultId,
        mistakes = mistakes,
        points = points,
        nick = nick,
        suspect = suspect
    )
}