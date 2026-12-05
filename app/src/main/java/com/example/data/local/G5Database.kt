package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FlashcardEntity::class, ReviewLogEntity::class],
    version = 3,
    exportSchema = false
)
abstract class G5Database : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao
    abstract fun reviewLogDao(): ReviewLogDao

    companion object {
        @Volatile
        private var INSTANCE: G5Database? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `flashcards_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `question` TEXT NOT NULL,
                        `answer` TEXT NOT NULL,
                        `compartment` INTEGER NOT NULL,
                        `dueAtMillis` INTEGER NOT NULL,
                        `reviewCount` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `lastReviewedAtMillis` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `flashcards_new` (
                        `id`, `question`, `answer`, `compartment`,
                        `dueAtMillis`, `reviewCount`, `createdAtMillis`, `lastReviewedAtMillis`
                    )
                    SELECT
                        `id`,
                        `question`,
                        `answer`,
                        CASE
                            WHEN `compartment` = 0 THEN 0
                            WHEN `compartment` = 1 THEN 1
                            WHEN `compartment` = 2 THEN 2
                            ELSE 3
                        END,
                        `dueEpochDay` * 86400000,
                        `reviewCount`,
                        `createdAtMillis`,
                        `lastReviewedAtMillis`
                    FROM `flashcards`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `flashcards`")
                db.execSQL("ALTER TABLE `flashcards_new` RENAME TO `flashcards`")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `review_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cardId` INTEGER NOT NULL,
                        `cardQuestion` TEXT NOT NULL,
                        `rating` TEXT NOT NULL,
                        `reviewedAtMillis` INTEGER NOT NULL,
                        `epochDay` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_epochDay` ON `review_logs` (`epochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_cardId` ON `review_logs` (`cardId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_reviewedAtMillis` ON `review_logs` (`reviewedAtMillis`)")
            }
        }

        fun getInstance(context: Context): G5Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    G5Database::class.java,
                    "g5_box_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
