package com.lately.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity

@Database(
    entities = [
        UserEntity::class,
        LifeAreaEntity::class,
        DailyCheckInEntity::class,
        AreaCheckInEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LatelyDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun lifeAreaDao(): LifeAreaDao
    abstract fun checkInDao(): CheckInDao

    companion object {
        @Volatile
        private var INSTANCE: LatelyDatabase? = null

        fun getInstance(context: Context): LatelyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LatelyDatabase::class.java,
                    "lately_database.db"
                )
                    // v1 -> v2 replaced the schema; old local data is intentionally wiped.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
