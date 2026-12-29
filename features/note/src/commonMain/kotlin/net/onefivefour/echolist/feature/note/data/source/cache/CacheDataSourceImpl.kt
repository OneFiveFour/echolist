package net.onefivefour.echolist.feature.note.data.source.cache

import net.onefivefour.echolist.core.database.data.DatabaseProvider
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import kotlin.time.Clock
import net.onefivefour.echolist.feature.note.domain.model.Note as DomainNote
import net.onefivefour.echolist.cache.Note as CacheNote

internal class CacheDataSourceImpl(
    private val databaseProvider: DatabaseProvider,
    private val currentTimeMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : CacheDataSource {

    override suspend fun saveNote(note: DomainNote) {
        val database = databaseProvider.get()
        database.notesQueries.insertOrReplace(
            id = note.id,
            parentDir = note.parentDir,
            title = note.title,
            content = note.content,
            updatedAt = note.updatedAt,
            cachedAt = currentTimeMillis()
        )
    }

    override suspend fun getNote(id: String): DomainNote? {
        val database = databaseProvider.get()
        return database.notesQueries.selectById(id).awaitAsOneOrNull()?.toDomain()
    }

    override suspend fun deleteNote(id: String) {
        val database = databaseProvider.get()
        database.notesQueries.deleteById(id)
    }

    override suspend fun clear() {
        val database = databaseProvider.get()
        database.notesQueries.deleteAll()
    }
}

private fun CacheNote.toDomain(): DomainNote {
    return DomainNote(
        id = id,
        parentDir = parentDir,
        title = title,
        content = content,
        updatedAt = updatedAt
    )
}
