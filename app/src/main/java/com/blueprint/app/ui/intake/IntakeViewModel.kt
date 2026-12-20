package com.blueprint.app.ui.intake

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.blueprint.app.BlueprintApp
import com.blueprint.app.data.ProjectRepository
import com.blueprint.app.data.ProjectSpec
import com.blueprint.app.data.ProjectSpecWithRooms
import com.blueprint.app.data.Room
import com.blueprint.app.domain.SpecOptions
import java.math.BigDecimal
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoomDraft(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val width: String = "",
    val depth: String = "",
    val nameError: String? = null,
    val widthError: String? = null,
    val depthError: String? = null,
) {
    val computedAreaSqFt: Double?
        get() {
            val w = width.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
            val d = depth.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
            return w * d
        }
}

private data class IntakeFormSnapshot(
    val lotWidth: String,
    val lotDepth: String,
    val targetSqFt: String,
    val buildingType: String,
    val stories: Int,
    val style: String,
    val roofType: String,
    val foundationType: String,
    val exteriorMaterial: String,
    val roofingMaterial: String,
    val flooring: String,
    val rooms: List<Triple<String, String, String>>,
)

data class IntakeUiState(
    val projectId: String? = null,
    val isLoading: Boolean = false,
    val hasSavedSpec: Boolean = false,
    val isDirty: Boolean = false,
    val isSaving: Boolean = false,
    val lotWidth: String = "",
    val lotDepth: String = "",
    val targetSqFt: String = "",
    val buildingType: String = SpecOptions.buildingTypes.first(),
    val stories: Int = SpecOptions.stories.first(),
    val style: String = SpecOptions.styles.first(),
    val roofType: String = SpecOptions.roofTypes.first(),
    val foundationType: String = SpecOptions.foundationTypes.first(),
    val exteriorMaterial: String = SpecOptions.exteriorMaterials.first(),
    val roofingMaterial: String = SpecOptions.roofingMaterials.first(),
    val flooring: String = SpecOptions.flooringOptions.first(),
    val rooms: List<RoomDraft> = emptyList(),
    val lotWidthError: String? = null,
    val lotDepthError: String? = null,
    val targetSqFtError: String? = null,
    val validationSummary: String? = null,
    val showSavedSnackbar: Boolean = false,
    val savedAtMillis: Long? = null,
) {
    val computedLotAreaSqFt: Double?
        get() {
            val w = lotWidth.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
            val d = lotDepth.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
            return w * d
        }

    val totalRoomsAreaSqFt: Double
        get() = rooms.sumOf { it.computedAreaSqFt ?: 0.0 }
}

class IntakeViewModel(
    private val repository: ProjectRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(IntakeUiState())
    val uiState: StateFlow<IntakeUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var lastSavedSnapshot: IntakeFormSnapshot? = null
    private var lastLoadedRelation: ProjectSpecWithRooms? = null

    fun bindProject(projectId: String?) {
        if (projectId == _uiState.value.projectId && observeJob != null) return

        observeJob?.cancel()
        lastSavedSnapshot = null
        lastLoadedRelation = null

        if (projectId == null) {
            _uiState.value = IntakeUiState(projectId = null, isLoading = false)
            return
        }

        _uiState.value = IntakeUiState(projectId = projectId, isLoading = true)
        observeJob = viewModelScope.launch {
            repository.observeSpecWithRooms(projectId).collect { relation ->
                val current = _uiState.value
                // Keep unsaved in-progress edits while the user is typing on the same project.
                if (!current.isLoading && current.isDirty && current.projectId == projectId) {
                    lastLoadedRelation = relation
                    return@collect
                }
                applyPersistedRelation(projectId, relation)
            }
        }
    }

    private fun applyPersistedRelation(projectId: String, relation: ProjectSpecWithRooms?) {
        lastLoadedRelation = relation
        if (relation == null) {
            val defaultState = IntakeUiState(
                projectId = projectId,
                isLoading = false,
                hasSavedSpec = false,
                isDirty = false,
            )
            lastSavedSnapshot = defaultState.toSnapshot()
            _uiState.value = defaultState
            return
        }

        val spec = relation.spec
        val roomDrafts = relation.rooms.map { room ->
            RoomDraft(
                id = room.id,
                name = room.name,
                width = formatNumber(room.width),
                depth = formatNumber(room.depth),
            )
        }
        val restored = IntakeUiState(
            projectId = projectId,
            isLoading = false,
            hasSavedSpec = true,
            isDirty = false,
            lotWidth = formatNumber(spec.lotWidth),
            lotDepth = formatNumber(spec.lotDepth),
            targetSqFt = spec.targetSqFt.toString(),
            buildingType = spec.buildingType,
            stories = spec.stories,
            style = spec.style,
            roofType = spec.roofType,
            foundationType = spec.foundationType,
            exteriorMaterial = spec.exteriorMaterial,
            roofingMaterial = spec.roofingMaterial,
            flooring = spec.flooring,
            rooms = roomDrafts,
            savedAtMillis = spec.updatedAt,
            showSavedSnackbar = _uiState.value.showSavedSnackbar,
        )
        lastSavedSnapshot = restored.toSnapshot()
        _uiState.value = restored
    }

    fun onSavedSnackbarShown() {
        _uiState.update { it.copy(showSavedSnackbar = false) }
    }

    fun onLotWidthChange(value: String) = updateForm {
        it.copy(lotWidth = value, lotWidthError = null, validationSummary = null)
    }

    fun onLotDepthChange(value: String) = updateForm {
        it.copy(lotDepth = value, lotDepthError = null, validationSummary = null)
    }

    fun onTargetSqFtChange(value: String) = updateForm {
        it.copy(targetSqFt = value, targetSqFtError = null, validationSummary = null)
    }

    fun onBuildingTypeChange(value: String) = updateForm {
        it.copy(buildingType = value, validationSummary = null)
    }

    fun onStoriesChange(value: Int) = updateForm {
        it.copy(stories = value, validationSummary = null)
    }

    fun onStyleChange(value: String) = updateForm {
        it.copy(style = value, validationSummary = null)
    }

    fun onRoofTypeChange(value: String) = updateForm {
        it.copy(roofType = value, validationSummary = null)
    }

    fun onFoundationTypeChange(value: String) = updateForm {
        it.copy(foundationType = value, validationSummary = null)
    }

    fun onExteriorMaterialChange(value: String) = updateForm {
        it.copy(exteriorMaterial = value, validationSummary = null)
    }

    fun onRoofingMaterialChange(value: String) = updateForm {
        it.copy(roofingMaterial = value, validationSummary = null)
    }

    fun onFlooringChange(value: String) = updateForm {
        it.copy(flooring = value, validationSummary = null)
    }

    fun addRoom() = updateForm { state ->
        state.copy(
            rooms = state.rooms + RoomDraft(),
            validationSummary = null,
        )
    }

    fun removeRoom(roomId: String) = updateForm { state ->
        state.copy(
            rooms = state.rooms.filterNot { it.id == roomId },
            validationSummary = null,
        )
    }

    fun onRoomNameChange(roomId: String, name: String) = updateRoom(roomId) { room ->
        room.copy(name = name, nameError = null)
    }

    fun onRoomWidthChange(roomId: String, width: String) = updateRoom(roomId) { room ->
        room.copy(width = width, widthError = null)
    }

    fun onRoomDepthChange(roomId: String, depth: String) = updateRoom(roomId) { room ->
        room.copy(depth = depth, depthError = null)
    }

    fun revertChanges() {
        val projectId = _uiState.value.projectId ?: return
        applyPersistedRelation(projectId, lastLoadedRelation)
    }

    fun saveSpec() {
        val current = _uiState.value
        val projectId = current.projectId ?: return
        if (current.isSaving) return

        val lotWidthVal = current.lotWidth.trim().toDoubleOrNull()
        val lotWidthError = when {
            current.lotWidth.isBlank() -> "Required"
            lotWidthVal == null || !lotWidthVal.isFinite() || lotWidthVal <= 0.0 -> "Enter a value > 0"
            else -> null
        }

        val lotDepthVal = current.lotDepth.trim().toDoubleOrNull()
        val lotDepthError = when {
            current.lotDepth.isBlank() -> "Required"
            lotDepthVal == null || !lotDepthVal.isFinite() || lotDepthVal <= 0.0 -> "Enter a value > 0"
            else -> null
        }

        val targetSqFtVal = current.targetSqFt.trim().toIntOrNull()
        val targetSqFtError = when {
            current.targetSqFt.isBlank() -> "Required"
            targetSqFtVal == null || targetSqFtVal <= 0 -> "Enter a whole number > 0"
            else -> null
        }

        val dropdownValid =
            current.buildingType in SpecOptions.buildingTypes &&
                current.stories in SpecOptions.stories &&
                current.style in SpecOptions.styles &&
                current.roofType in SpecOptions.roofTypes &&
                current.foundationType in SpecOptions.foundationTypes &&
                current.exteriorMaterial in SpecOptions.exteriorMaterials &&
                current.roofingMaterial in SpecOptions.roofingMaterials &&
                current.flooring in SpecOptions.flooringOptions

        val parsedRoomEntities = mutableListOf<Room>()
        var hasRoomError = false
        val validatedRooms = current.rooms.mapIndexed { index, room ->
            val nameErr = if (room.name.trim().isEmpty()) "Room name required" else null
            val wVal = room.width.trim().toDoubleOrNull()
            val wErr = when {
                room.width.isBlank() -> "Required"
                wVal == null || !wVal.isFinite() || wVal <= 0.0 -> "Must be > 0"
                else -> null
            }
            val dVal = room.depth.trim().toDoubleOrNull()
            val dErr = when {
                room.depth.isBlank() -> "Required"
                dVal == null || !dVal.isFinite() || dVal <= 0.0 -> "Must be > 0"
                else -> null
            }
            if (nameErr != null || wErr != null || dErr != null) {
                hasRoomError = true
            } else {
                parsedRoomEntities += Room(
                    id = room.id,
                    projectId = projectId,
                    name = room.name.trim(),
                    width = checkNotNull(wVal),
                    depth = checkNotNull(dVal),
                    sortOrder = index,
                )
            }
            room.copy(nameError = nameErr, widthError = wErr, depthError = dErr)
        }

        val hasError = lotWidthError != null ||
            lotDepthError != null ||
            targetSqFtError != null ||
            !dropdownValid ||
            hasRoomError

        if (hasError) {
            _uiState.update {
                it.copy(
                    lotWidthError = lotWidthError,
                    lotDepthError = lotDepthError,
                    targetSqFtError = targetSqFtError,
                    rooms = validatedRooms,
                    validationSummary = "Fix highlighted fields before saving.",
                )
            }
            return
        }

        val now = System.currentTimeMillis()
        val specEntity = ProjectSpec(
            projectId = projectId,
            lotWidth = checkNotNull(lotWidthVal),
            lotDepth = checkNotNull(lotDepthVal),
            buildingType = current.buildingType,
            stories = current.stories,
            targetSqFt = checkNotNull(targetSqFtVal),
            style = current.style,
            roofType = current.roofType,
            foundationType = current.foundationType,
            exteriorMaterial = current.exteriorMaterial,
            roofingMaterial = current.roofingMaterial,
            flooring = current.flooring,
            updatedAt = now,
        )

        _uiState.update { it.copy(isSaving = true, validationSummary = null) }
        viewModelScope.launch {
            val saveResult = runCatching {
                repository.saveSpecAndRooms(specEntity, parsedRoomEntities)
            }
            if (_uiState.value.projectId != projectId) return@launch

            saveResult.onSuccess {
                val formattedRooms = parsedRoomEntities.map { r ->
                    RoomDraft(
                        id = r.id,
                        name = r.name,
                        width = formatNumber(r.width),
                        depth = formatNumber(r.depth),
                    )
                }
                val savedSnapshotState = current.copy(
                    isSaving = false,
                    hasSavedSpec = true,
                    isDirty = false,
                    lotWidth = formatNumber(specEntity.lotWidth),
                    lotDepth = formatNumber(specEntity.lotDepth),
                    targetSqFt = specEntity.targetSqFt.toString(),
                    rooms = formattedRooms,
                    lotWidthError = null,
                    lotDepthError = null,
                    targetSqFtError = null,
                    validationSummary = null,
                    savedAtMillis = now,
                    showSavedSnackbar = true,
                )
                lastLoadedRelation = ProjectSpecWithRooms(specEntity, parsedRoomEntities)
                lastSavedSnapshot = savedSnapshotState.toSnapshot()
                _uiState.update { latest ->
                    if (latest.toSnapshot() == current.toSnapshot()) {
                        savedSnapshotState
                    } else {
                        latest.copy(
                            isSaving = false,
                            hasSavedSpec = true,
                            isDirty = latest.toSnapshot() != lastSavedSnapshot,
                            savedAtMillis = now,
                            showSavedSnackbar = true,
                        )
                    }
                }
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isSaving = false,
                        validationSummary = error.localizedMessage ?: "Failed to save specification.",
                    )
                }
            }
        }
    }

    private fun updateRoom(roomId: String, transform: (RoomDraft) -> RoomDraft) = updateForm { state ->
        state.copy(
            rooms = state.rooms.map { if (it.id == roomId) transform(it) else it },
            validationSummary = null,
        )
    }

    private fun updateForm(transform: (IntakeUiState) -> IntakeUiState) {
        _uiState.update { previous ->
            val next = transform(previous)
            val dirty = next.toSnapshot() != lastSavedSnapshot
            next.copy(isDirty = dirty)
        }
    }

    private fun IntakeUiState.toSnapshot(): IntakeFormSnapshot = IntakeFormSnapshot(
        lotWidth = lotWidth.trim(),
        lotDepth = lotDepth.trim(),
        targetSqFt = targetSqFt.trim(),
        buildingType = buildingType,
        stories = stories,
        style = style,
        roofType = roofType,
        foundationType = foundationType,
        exteriorMaterial = exteriorMaterial,
        roofingMaterial = roofingMaterial,
        flooring = flooring,
        rooms = rooms.map { Triple(it.name.trim(), it.width.trim(), it.depth.trim()) },
    )

    companion object {
        fun formatNumber(value: Double): String {
            if (!value.isFinite()) return ""
            return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
        }

        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as? BlueprintApp,
                ) { "BlueprintApp must be registered as android:name in AndroidManifest.xml" }
                return IntakeViewModel(
                    repository = app.container.projectRepository,
                ) as T
            }
        }
    }
}
