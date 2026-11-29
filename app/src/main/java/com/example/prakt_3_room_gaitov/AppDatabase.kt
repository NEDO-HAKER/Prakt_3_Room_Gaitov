package com.example.prakt_3_room_gaitov

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    version = 1,
    entities = [DifficultyLevelsDbEntity::class, ResultsDbEntity::class, StatisticDbEntity::class]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun getStatisticDao(): StatisticDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "database.db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL("INSERT INTO results (id, result_name) VALUES (1, 'Победа')")
                            db.execSQL("INSERT INTO results (id, result_name) VALUES (2, 'Не победа')")

                            db.execSQL("INSERT INTO difficulty_levels (id, difficulty_name) VALUES (1, 'Сложно')")
                            db.execSQL("INSERT INTO difficulty_levels (id, difficulty_name) VALUES (2, 'Нормально')")
                            db.execSQL("INSERT INTO difficulty_levels (id, difficulty_name) VALUES (3, 'Легко')")
                        }
                    })
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}