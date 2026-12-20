package com.blueprint.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchNoteDao {
    @Query("SELECT * FROM research_notes WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeByProject(projectId: String): Flow<List<ResearchNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: ResearchNote)

    @Delete
    suspend fun delete(note: ResearchNote)

    @Query("DELETE FROM research_notes WHERE id = :noteId")
    suspend fun deleteById(noteId: String)
}
