package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HistoryEntity::class, LessonProgressEntity::class, QuizProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MorseDatabase : RoomDatabase() {

    abstract fun morseDao(): MorseDao

    companion object {
        @Volatile
        private var INSTANCE: MorseDatabase? = null

        fun getDatabase(context: Context): MorseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MorseDatabase::class.java,
                    "morse_studio_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
