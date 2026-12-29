package net.onefivefour.echolist.core.database.di

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import net.onefivefour.echolist.cache.EchoListDatabase
import java.nio.file.Files

class DesktopDatabaseDriverTest : FunSpec({

    test("existing desktop databases reopen without recreating the schema") {
        val databasePath = Files.createTempDirectory("desktop-db").resolve("echolist.db")
        runTest {
            createDesktopSqlDriver(databasePath).use { driver ->
                EchoListDatabase(driver).notesQueries.insertOrReplace(
                    "note-1",
                    "projects",
                    "Desktop note",
                    "Persistence matters",
                    1234L,
                    1234L
                )
            }
            createDesktopSqlDriver(databasePath).use { driver ->
                val saved = EchoListDatabase(driver).notesQueries.selectById("note-1").executeAsOne()
                saved.content shouldBe "Persistence matters"
                saved.title shouldBe "Desktop note"
                saved.parentDir shouldBe "projects"
                saved.updatedAt shouldBe 1234L
            }
        }
    }
})
