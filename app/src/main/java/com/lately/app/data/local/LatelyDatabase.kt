package com.lately.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.JournalEntryEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity

@Database(
    entities = [
        UserEntity::class,
        LifeAreaEntity::class,
        DailyCheckInEntity::class,
        AreaCheckInEntity::class,
        JournalEntryEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class LatelyDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun lifeAreaDao(): LifeAreaDao
    abstract fun checkInDao(): CheckInDao
    abstract fun journalDao(): JournalDao

    companion object {
        private const val NAME = "lately_database.db"

        @Volatile
        private var INSTANCE: LatelyDatabase? = null

        /** v2 -> v3: settings, moods on check-ins, journal and memories. Keeps all existing data. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN reminderTime TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN textScale REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE users ADD COLUMN reduceMotion INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE users ADD COLUMN haptics INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE users ADD COLUMN privateNotifications INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE users ADD COLUMN petalShape TEXT NOT NULL DEFAULT 'ROUND'")
                db.execSQL("ALTER TABLE users ADD COLUMN faceStyle TEXT NOT NULL DEFAULT 'CLASSIC'")
                db.execSQL("ALTER TABLE users ADD COLUMN accessory TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE users ADD COLUMN faceColor TEXT NOT NULL DEFAULT 'BUTTER'")

                db.execSQL("ALTER TABLE daily_checkins ADD COLUMN mood TEXT")
                db.execSQL("ALTER TABLE daily_checkins ADD COLUMN moodStrength INTEGER NOT NULL DEFAULT 2")
                db.execSQL("ALTER TABLE daily_checkins ADD COLUMN contexts TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `journal_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`dateString` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, " +
                        "`body` TEXT NOT NULL, `prompt` TEXT, `mood` TEXT, `isDraft` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_journal_entries_createdAt` ON `journal_entries` (`createdAt`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `memories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`dateString` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `title` TEXT NOT NULL, " +
                        "`note` TEXT NOT NULL, `photoFile` TEXT)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_memories_createdAt` ON `memories` (`createdAt`)")
            }
        }

        /** v3 -> v4: an optional aim per area, the petal fill style, and Memories removed. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN fillStyle TEXT NOT NULL DEFAULT 'SOFT'")
                db.execSQL("ALTER TABLE life_areas ADD COLUMN goal INTEGER NOT NULL DEFAULT 0")
                db.execSQL("DROP TABLE IF EXISTS memories")
            }
        }

        /** v4 -> v5: choice of face (flower or cat) and a custom accent color. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN faceKind TEXT NOT NULL DEFAULT 'CAT'")
                db.execSQL("ALTER TABLE users ADD COLUMN accent TEXT NOT NULL DEFAULT 'AUTO'")
            }
        }

        fun getInstance(context: Context): LatelyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: open(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun build(context: Context) = Room.databaseBuilder(context, LatelyDatabase::class.java, NAME)
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            // Version 1 predates the life-areas model and cannot be carried over.
            .fallbackToDestructiveMigrationFrom(1)
            .build()

        /**
         * Opens the database once up front. If Room rejects the file's schema, the database is
         * recreated rather than leaving the app in a crash loop.
         */
        private fun open(context: Context): LatelyDatabase {
            val db = build(context)
            return try {
                db.openHelper.writableDatabase
                db
            } catch (e: IllegalStateException) {
                db.close()
                context.deleteDatabase(NAME)
                build(context)
            }
        }
    }
}
