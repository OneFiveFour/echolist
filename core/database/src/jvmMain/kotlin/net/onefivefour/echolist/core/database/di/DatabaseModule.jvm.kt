package net.onefivefour.echolist.core.database.di

import app.cash.sqldelight.async.coroutines.synchronous
import net.onefivefour.echolist.core.database.data.DatabaseProvider
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import net.onefivefour.echolist.cache.EchoListDatabase
import net.onefivefour.echolist.core.files.platform.echoListDatabasePath
import org.koin.dsl.module
import java.nio.file.Files
import java.nio.file.Path

actual val databaseModule = module {
    single { DatabaseProvider { get<EchoListDatabase>() } }
    single<SqlDriver> {
        createDesktopSqlDriver()
    }

    single {
        EchoListDatabase(driver = get())
    }
}

internal fun createDesktopSqlDriver(databasePath: Path = echoListDatabasePath()): SqlDriver {
    val absolutePath = databasePath.toAbsolutePath()
    absolutePath.parent?.let(Files::createDirectories)

    val hasDatabaseFile = Files.exists(absolutePath) && Files.size(absolutePath) > 0L
    return JdbcSqliteDriver("jdbc:sqlite:$absolutePath").also { driver ->
        if (!hasDatabaseFile) {
            EchoListDatabase.Schema.synchronous().create(driver)
        }
    }
}
