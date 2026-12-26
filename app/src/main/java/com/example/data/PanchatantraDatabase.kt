package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [StoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PanchatantraDatabase : RoomDatabase() {
    abstract fun panchatantraDao(): PanchatantraDao

    companion object {
        @Volatile
        private var instance: PanchatantraDatabase? = null

        fun getInstance(context: Context): PanchatantraDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PanchatantraDatabase::class.java,
                    "panchatantra_offline.db"
                ).build().also { instance = it }
            }
        }
    }
}
