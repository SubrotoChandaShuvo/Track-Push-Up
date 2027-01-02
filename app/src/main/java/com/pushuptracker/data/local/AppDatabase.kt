package com.pushuptracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pushuptracker.data.local.dao.PushUpEntryDao
import com.pushuptracker.data.local.dao.PushUpTypeDao
import com.pushuptracker.data.local.dao.WorkoutSessionDao
import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.entity.WorkoutSessionEntity

@Database(
    entities = [
        PushUpTypeEntity::class,
        PushUpEntryEntity::class,
        WorkoutSessionEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pushUpTypeDao(): PushUpTypeDao
    abstract fun pushUpEntryDao(): PushUpEntryDao
    abstract fun workoutSessionDao(): WorkoutSessionDao

    companion object {
        private const val DATABASE_NAME = "push_up_tracker.db"

        val DEFAULT_TYPES: List<String> = listOf(
            "Standard",
            "Wide",
            "Diamond",
            "Close-grip",
            "Incline",
            "Decline",
            "Knee",
            "Pike",
            "Archer",
            "Clap",
            "Hindu",
            "Spiderman",
            "One-arm",
            "Pseudo Planche"
        )

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `duration_seconds` INTEGER NOT NULL,
                        `local_date` TEXT NOT NULL,
                        `started_at_millis` INTEGER NOT NULL,
                        `ended_at_millis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_workout_sessions_local_date` ON `workout_sessions` (`local_date`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        val now = System.currentTimeMillis()
                        db.beginTransaction()
                        try {
                            DEFAULT_TYPES.forEachIndexed { index, name ->
                                val safeName = name.replace("'", "''")
                                db.execSQL(
                                    """
                                    INSERT INTO push_up_types (name, is_default, is_hidden, sort_order, created_at_millis)
                                    VALUES ('$safeName', 1, 0, $index, $now)
                                    """.trimIndent()
                                )
                            }
                            db.setTransactionSuccessful()
                        } finally {
                            db.endTransaction()
                        }
                    }
                })
                .build()
        }
    }
}
