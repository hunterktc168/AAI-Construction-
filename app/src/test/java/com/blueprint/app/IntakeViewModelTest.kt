package com.blueprint.app

import android.content.Context
import androidx.room.Room as RoomDb
import androidx.test.core.app.ApplicationProvider
import com.blueprint.app.data.AppDatabase
import com.blueprint.app.data.ProjectRepository
import com.blueprint.app.ui.intake.IntakeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IntakeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var database: AppDatabase
    private lateinit var repository: ProjectRepository
    private lateinit var viewModel: IntakeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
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
        viewModel = IntakeViewModel(repository)
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun formatNumber_preservesPrecisionAndAvoidsOverflow() {
        assertEquals("12", IntakeViewModel.formatNumber(12.0))
        assertEquals("12.375", IntakeViewModel.formatNumber(12.375))
        assertEquals("100000000000000000000", IntakeViewModel.formatNumber(1e20))
        assertEquals("", IntakeViewModel.formatNumber(Double.NaN))
    }

    @Test
    fun saveSpec_validatesAndConsumesSnackbarEventOnce() = runTest(testDispatcher) {
        val project = repository.createProject("Test House")
        viewModel.bindProject(project.id)
        advanceUntilIdle()

        // Invalid save blocked
        viewModel.saveSpec()
        assertNotNull(viewModel.uiState.value.lotWidthError)
        assertNotNull(viewModel.uiState.value.lotDepthError)
        assertNotNull(viewModel.uiState.value.targetSqFtError)

        // Valid save succeeds and emits one-shot snackbar flag
        viewModel.onLotWidthChange("50.25")
        viewModel.onLotDepthChange("100.125")
        viewModel.onTargetSqFtChange("2200")
        viewModel.addRoom()
        val roomId = viewModel.uiState.value.rooms.single().id
        viewModel.onRoomNameChange(roomId, "Kitchen")
        viewModel.onRoomWidthChange(roomId, "14.5")
        viewModel.onRoomDepthChange(roomId, "12.375")

        viewModel.saveSpec()
        advanceUntilIdle()
        val savedState = viewModel.uiState.first { !it.isSaving }
        assertTrue(
            "Expected showSavedSnackbar=true, but got isSaving=${savedState.isSaving}, error=${savedState.validationSummary}",
            savedState.showSavedSnackbar,
        )
        assertFalse(savedState.isDirty)
        assertEquals("100.125", savedState.lotDepth)
        assertEquals("12.375", savedState.rooms.single().depth)

        viewModel.onSavedSnackbarShown()
        assertFalse(viewModel.uiState.value.showSavedSnackbar)

        val persisted = repository.observeSpecWithRooms(project.id).first()!!
        assertEquals(100.125, persisted.spec.lotDepth, 0.0)
        assertEquals(12.375, persisted.rooms.single().depth, 0.0)
    }
}
