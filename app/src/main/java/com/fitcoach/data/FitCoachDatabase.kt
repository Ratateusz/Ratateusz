package com.fitcoach.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        WorkoutSession::class,
        WorkoutSet::class,
        Exercise::class,
        AIFeedback::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FitCoachDatabase : RoomDatabase() {
    abstract fun fitCoachDao(): FitCoachDao

    companion object {
        @Volatile
        private var INSTANCE: FitCoachDatabase? = null

        fun getDatabase(context: Context): FitCoachDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitCoachDatabase::class.java,
                    "fitcoach_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
