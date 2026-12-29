package net.onefivefour.echolist.feature.note.data.source.cache

import net.onefivefour.echolist.feature.note.domain.model.Note

internal interface CacheDataSource {
    suspend fun saveNote(note: Note)
    suspend fun getNote(id: String): Note?
    suspend fun deleteNote(id: String)
    suspend fun clear()
}
