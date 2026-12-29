package net.onefivefour.echolist.feature.note.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.onefivefour.echolist.feature.note.data.mapper.NoteMapper
import net.onefivefour.echolist.feature.note.domain.model.CreateNoteParams
import net.onefivefour.echolist.feature.note.domain.model.Note
import net.onefivefour.echolist.feature.note.domain.model.UpdateNoteParams
import net.onefivefour.echolist.feature.note.data.source.cache.CacheDataSource
import net.onefivefour.echolist.feature.note.data.source.network.NoteRemoteDataSource
import net.onefivefour.echolist.core.networking.data.error.NetworkException
import net.onefivefour.echolist.core.files.domain.DirectoryChangeNotifier
import net.onefivefour.echolist.feature.note.domain.repository.NotesRepository
import notes.v1.DeleteNoteRequest
import notes.v1.GetNoteRequest

internal class NotesRepositoryImpl(
    private val noteRemoteDataSource: NoteRemoteDataSource,
    private val cacheDataSource: CacheDataSource,
    private val directoryChangeNotifier: DirectoryChangeNotifier,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
) : NotesRepository, AutoCloseable {

    override fun close() {
        backgroundScope.coroutineContext[Job]?.cancel()
    }

    override suspend fun createNote(params: CreateNoteParams): Result<Note> = withContext(dispatcher) {
        try {
            val request = NoteMapper.toProto(params)
            val response = noteRemoteDataSource.createNote(request)
            val note = NoteMapper.toDomain(response)
            cacheDataSource.saveNote(note)
            directoryChangeNotifier.notifyChanged(params.parentDir)
            Result.success(note)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getNote(noteId: String): Result<Note> = withContext(dispatcher) {
        val cached = cacheDataSource.getNote(noteId)
        if (cached != null) {
            // Return cached data immediately, refresh in background
            backgroundScope.launch {
                try {
                    val request = GetNoteRequest(id = noteId)
                    val response = noteRemoteDataSource.getNote(request)
                    val note = NoteMapper.toDomain(response)
                    cacheDataSource.saveNote(note)
                } catch (_: Exception) {
                    // Background refresh failure is non-fatal
                }
            }
            Result.success(cached)
        } else {
            // No cache — go to network directly
            try {
                val request = GetNoteRequest(id = noteId)
                val response = noteRemoteDataSource.getNote(request)
                val note = NoteMapper.toDomain(response)
                cacheDataSource.saveNote(note)
                Result.success(note)
            } catch (e: NetworkException) {
                Result.failure(e)
            }
        }
    }

    override suspend fun updateNote(params: UpdateNoteParams): Result<Note> = withContext(dispatcher) {
        try {
            val request = NoteMapper.toProto(params)
            val response = noteRemoteDataSource.updateNote(request)
            val note = NoteMapper.toDomain(response)
            cacheDataSource.saveNote(note)
            directoryChangeNotifier.notifyChanged(note.parentDir)
            Result.success(note)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNote(noteId: String): Result<Unit> = withContext(dispatcher) {
        try {
            val cached = cacheDataSource.getNote(noteId)
            val request = DeleteNoteRequest(id = noteId)
            noteRemoteDataSource.deleteNote(request)
            cacheDataSource.deleteNote(noteId)
            cached?.let {
                directoryChangeNotifier.notifyChanged(it.parentDir)
            }
            Result.success(Unit)
        } catch (e: NetworkException) {
            Result.failure(e)
        }
    }
}
