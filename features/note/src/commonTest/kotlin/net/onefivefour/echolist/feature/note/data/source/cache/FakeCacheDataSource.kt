package net.onefivefour.echolist.feature.note.data.source.cache

import net.onefivefour.echolist.feature.note.domain.model.Note

internal class FakeCacheDataSource : CacheDataSource {

    private val notes = mutableMapOf<String, Note>()

    override suspend fun saveNote(note: Note) {
        notes[note.id] = note
    }

    override suspend fun getNote(id: String): Note? = notes[id]

    override suspend fun deleteNote(id: String) {
        notes.remove(id)
    }

    override suspend fun clear() {
        notes.clear()
    }
}
