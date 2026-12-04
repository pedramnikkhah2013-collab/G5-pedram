package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.G5Database
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class G5DatabaseMigrationTest {

    @Test
    fun migrate1To2_preservesCardsAndMatchesSchema() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val dbName = "migration_test_g5.db"
            context.deleteDatabase(dbName)

            val dbFile = context.getDatabasePath(dbName)
            dbFile.parentFile?.mkdirs()

            val legacyDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            legacyDb.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `flashcards` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `question` TEXT NOT NULL,
                    `answer` TEXT NOT NULL,
                    `compartment` INTEGER NOT NULL,
                    `dueEpochDay` INTEGER NOT NULL,
                    `reviewCount` INTEGER NOT NULL,
                    `createdAtMillis` INTEGER NOT NULL,
                    `lastReviewedAtMillis` INTEGER
                )
                """.trimIndent()
            )
            legacyDb.execSQL(
                """
                INSERT INTO `flashcards` (`id`, `question`, `answer`, `compartment`, `dueEpochDay`, `reviewCount`, `createdAtMillis`, `lastReviewedAtMillis`)
                VALUES (1, 'پرسش نمونه', 'پاسخ نمونه', 4, 20000, 2, 1700000000000, NULL)
                """.trimIndent()
            )
            legacyDb.version = 1
            legacyDb.close()

            val roomDb = Room.databaseBuilder(context, G5Database::class.java, dbName)
                .addMigrations(G5Database.MIGRATION_1_2)
                .allowMainThreadQueries()
                .build()

            val cards = roomDb.flashcardDao().observeAllCards().first()
            assertEquals(1, cards.size)
            assertEquals("پرسش نمونه", cards[0].question)
            assertEquals(3, cards[0].compartment)
            assertEquals(20000L * 86_400_000L, cards[0].dueAtMillis)

            roomDb.close()
            context.deleteDatabase(dbName)
        }
    }
}
