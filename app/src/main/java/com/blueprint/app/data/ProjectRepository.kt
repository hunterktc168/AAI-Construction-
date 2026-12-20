package com.blueprint.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val projectSpecDao: ProjectSpecDao,
    private val artifactDao: ArtifactDao,
    private val researchNoteDao: ResearchNoteDao,
) {
    fun observeProjects(): Flow<List<Project>> = projectDao.observeAll()

    fun observeProject(projectId: String): Flow<Project?> = projectDao.observeById(projectId)

    suspend fun getProject(projectId: String): Project? = projectDao.getById(projectId)

    suspend fun createProject(name: String): Project {
        val now = System.currentTimeMillis()
        val project = Project(
            name = name.trim(),
            createdAt = now,
            updatedAt = now,
        )
        projectDao.insert(project)
        return project
    }

    suspend fun renameProject(projectId: String, newName: String) {
        projectDao.rename(
            projectId = projectId,
            name = newName.trim(),
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun deleteProject(projectId: String) {
        projectDao.deleteById(projectId)
    }

    fun observeSpecWithRooms(projectId: String): Flow<ProjectSpecWithRooms?> =
        projectSpecDao.observeSpecWithRooms(projectId).map { relation ->
            relation?.copy(
                rooms = relation.rooms.sortedWith(compareBy<Room> { it.sortOrder }.thenBy { it.name }),
            )
        }

    suspend fun saveSpecAndRooms(spec: ProjectSpec, rooms: List<Room>) {
        val updatedAt = if (spec.updatedAt > 0L) spec.updatedAt else System.currentTimeMillis()
        val orderedRooms = rooms.mapIndexed { index, room ->
            room.copy(
                projectId = spec.projectId,
                name = room.name.trim(),
                sortOrder = index,
            )
        }
        projectSpecDao.replaceSpecAndRooms(
            spec = spec.copy(updatedAt = updatedAt),
            rooms = orderedRooms,
        )
    }

    fun observeArtifacts(projectId: String): Flow<List<Artifact>> =
        artifactDao.observeByProject(projectId)

    suspend fun saveArtifact(artifact: Artifact) {
        artifactDao.insert(artifact)
    }

    fun observeResearchNotes(projectId: String): Flow<List<ResearchNote>> =
        researchNoteDao.observeByProject(projectId)

    suspend fun saveResearchNote(note: ResearchNote) {
        researchNoteDao.insert(note)
    }

    suspend fun deleteResearchNote(noteId: String) {
        researchNoteDao.deleteById(noteId)
    }
}
