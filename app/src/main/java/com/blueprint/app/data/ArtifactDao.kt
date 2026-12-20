package com.blueprint.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtifactDao {
    @Query("SELECT * FROM artifacts WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun observeByProject(projectId: String): Flow<List<Artifact>>

    @Query(
        "SELECT * FROM artifacts WHERE projectId = :projectId AND type = :type ORDER BY createdAt DESC",
    )
    fun observeByProjectAndType(projectId: String, type: String): Flow<List<Artifact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(artifact: Artifact)

    @Delete
    suspend fun delete(artifact: Artifact)

    @Query("DELETE FROM artifacts WHERE id = :artifactId")
    suspend fun deleteById(artifactId: String)
}
