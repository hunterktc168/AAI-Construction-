package com.blueprint.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectSpecDao {
    @Transaction
    @Query("SELECT * FROM project_specs WHERE projectId = :projectId LIMIT 1")
    fun observeSpecWithRooms(projectId: String): Flow<ProjectSpecWithRooms?>

    @Query("SELECT * FROM project_specs WHERE projectId = :projectId LIMIT 1")
    suspend fun getByProjectId(projectId: String): ProjectSpec?

    @Query("SELECT * FROM rooms WHERE projectId = :projectId ORDER BY sortOrder ASC, name ASC")
    suspend fun getRoomsForProject(projectId: String): List<Room>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpec(spec: ProjectSpec)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRooms(rooms: List<Room>)

    @Query("DELETE FROM rooms WHERE projectId = :projectId")
    suspend fun deleteRoomsForProject(projectId: String)

    @Query("DELETE FROM project_specs WHERE projectId = :projectId")
    suspend fun deleteSpecByProjectId(projectId: String)

    @Query("UPDATE projects SET updatedAt = :updatedAt WHERE id = :projectId")
    suspend fun touchProjectUpdatedAt(projectId: String, updatedAt: Long)

    @Transaction
    suspend fun replaceSpecAndRooms(spec: ProjectSpec, rooms: List<Room>) {
        upsertSpec(spec)
        deleteRoomsForProject(spec.projectId)
        if (rooms.isNotEmpty()) {
            insertRooms(rooms)
        }
        touchProjectUpdatedAt(spec.projectId, spec.updatedAt)
    }
}
