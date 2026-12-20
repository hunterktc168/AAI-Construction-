package com.blueprint.app

import android.content.Context
import androidx.room.Room as RoomDb
import androidx.test.core.app.ApplicationProvider
import com.blueprint.app.data.AppDatabase
import com.blueprint.app.data.Artifact
import com.blueprint.app.data.ProjectRepository
import com.blueprint.app.data.ProjectSpec
import com.blueprint.app.data.ResearchNote
import com.blueprint.app.data.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppDatabaseTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: ProjectRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = RoomDb.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ProjectRepository(
            projectDao = database.projectDao(),
            projectSpecDao = database.projectSpecDao(),
            artifactDao = database.artifactDao(),
            researchNoteDao = database.researchNoteDao(),
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun createRenameAndDeleteProject_cascadesChildrenAndSpec() = runTest {
        val created = repository.createProject("Lakeside Cabin")
        assertEquals(listOf(created), repository.observeProjects().first())

        repository.renameProject(created.id, "Cedar Studio Cabin")
        val renamed = repository.getProject(created.id)
        assertEquals("Cedar Studio Cabin", renamed?.name)

        repository.saveSpecAndRooms(
            spec = ProjectSpec(
                projectId = created.id,
                lotWidth = 50.0,
                lotDepth = 100.0,
                buildingType = "house",
                stories = 1,
                targetSqFt = 1200,
                style = "craftsman",
                roofType = "gable",
                foundationType = "crawlspace",
                exteriorMaterial = "wood",
                roofingMaterial = "metal",
                flooring = "wood",
            ),
            rooms = listOf(
                Room(projectId = created.id, name = "Great Room", width = 20.0, depth = 16.0),
            ),
        )
        repository.saveArtifact(
            Artifact(
                projectId = created.id,
                type = "BLUEPRINT_PDF",
                filePath = "/files/plan.pdf",
            ),
        )
        repository.saveResearchNote(
            ResearchNote(
                projectId = created.id,
                query = "gable roof overhang",
                snippetsJson = "[\"Standard 12-24 inch overhang\"]",
                urlsJson = "[\"https://example.com\"]",
            ),
        )

        assertNotNull(repository.observeSpecWithRooms(created.id).first())
        assertEquals(1, repository.observeArtifacts(created.id).first().size)
        assertEquals(1, repository.observeResearchNotes(created.id).first().size)

        repository.deleteProject(created.id)

        assertTrue(repository.observeProjects().first().isEmpty())
        assertNull(repository.observeSpecWithRooms(created.id).first())
        assertTrue(repository.observeArtifacts(created.id).first().isEmpty())
        assertTrue(repository.observeResearchNotes(created.id).first().isEmpty())
    }

    @Test
    fun saveSpecAndRooms_persistsExactStateAndHandlesAddRemove() = runTest {
        val project = repository.createProject("Villa Courtyard")

        val spec = ProjectSpec(
            projectId = project.id,
            lotWidth = 80.5,
            lotDepth = 120.25,
            buildingType = "villa",
            stories = 2,
            targetSqFt = 2850,
            style = "modern",
            roofType = "flat",
            foundationType = "slab",
            exteriorMaterial = "stucco",
            roofingMaterial = "tile",
            flooring = "concrete",
        )
        val initialRooms = listOf(
            Room(projectId = project.id, name = "Living", width = 24.0, depth = 18.0),
            Room(projectId = project.id, name = "Kitchen", width = 16.5, depth = 14.0),
            Room(projectId = project.id, name = "Primary Suite", width = 18.0, depth = 15.0),
        )

        repository.saveSpecAndRooms(spec, initialRooms)

        val loaded = repository.observeSpecWithRooms(project.id).first()
        assertNotNull(loaded)
        assertEquals(80.5, loaded!!.spec.lotWidth, 0.0001)
        assertEquals(120.25, loaded.spec.lotDepth, 0.0001)
        assertEquals("villa", loaded.spec.buildingType)
        assertEquals(2, loaded.spec.stories)
        assertEquals(2850, loaded.spec.targetSqFt)
        assertEquals("modern", loaded.spec.style)
        assertEquals("flat", loaded.spec.roofType)
        assertEquals("slab", loaded.spec.foundationType)
        assertEquals("stucco", loaded.spec.exteriorMaterial)
        assertEquals("tile", loaded.spec.roofingMaterial)
        assertEquals("concrete", loaded.spec.flooring)
        assertEquals(listOf("Living", "Kitchen", "Primary Suite"), loaded.rooms.map { it.name })

        // Update spec and remove middle room, add new room
        val updatedRooms = listOf(
            loaded.rooms[0],
            loaded.rooms[2],
            Room(projectId = project.id, name = "Studio", width = 12.0, depth = 10.0),
        )
        repository.saveSpecAndRooms(spec.copy(stories = 3, flooring = "wood"), updatedRooms)

        val reloaded = repository.observeSpecWithRooms(project.id).first()!!
        assertEquals(3, reloaded.spec.stories)
        assertEquals("wood", reloaded.spec.flooring)
        assertEquals(listOf("Living", "Primary Suite", "Studio"), reloaded.rooms.map { it.name })
        assertEquals(listOf(0, 1, 2), reloaded.rooms.map { it.sortOrder })
    }
}
