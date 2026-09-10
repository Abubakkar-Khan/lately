package com.lately.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.GoalEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        LifeAreaEntity::class,
        DailyCheckInEntity::class,
        AreaCheckInEntity::class,
        GoalEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LatelyDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun lifeAreaDao(): LifeAreaDao
    abstract fun checkInDao(): CheckInDao
    abstract fun goalDao(): GoalDao

    companion object {
        @Volatile
        private var INSTANCE: LatelyDatabase? = null

        val DEFAULT_AREAS = listOf(
            LifeAreaEntity("relationships", "Relationships", "❤️", "#F6A6B8", isSelected = true, displayOrder = 0),
            LifeAreaEntity("health", "Health", "💪", "#9FBE78", isSelected = true, displayOrder = 1),
            LifeAreaEntity("learning", "Learning", "📚", "#B9A6DB", isSelected = true, displayOrder = 2),
            LifeAreaEntity("work", "Work", "💼", "#91A9D6", isSelected = true, displayOrder = 3),
            LifeAreaEntity("growth", "Personal Growth", "🌱", "#FFD35A", isSelected = true, displayOrder = 4),
            LifeAreaEntity("rest", "Rest", "😴", "#C7B9E5", isSelected = true, displayOrder = 5),
            LifeAreaEntity("family", "Family", "👨‍👩‍👧", "#FF8A55", isSelected = false, displayOrder = 6),
            LifeAreaEntity("peace", "Peace", "🧘", "#A8DADC", isSelected = false, displayOrder = 7)
        )

        fun getInstance(context: Context): LatelyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LatelyDatabase::class.java,
                    "lately_database.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).lifeAreaDao().insertAll(DEFAULT_AREAS)
                                getInstance(context).userDao().insertOrUpdate(
                                    UserEntity(id = 1, name = "Abdullah", isOnboarded = false)
                                )
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
