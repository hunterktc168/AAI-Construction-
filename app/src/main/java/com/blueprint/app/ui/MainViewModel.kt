package com.blueprint.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.blueprint.app.BlueprintApp
import com.blueprint.app.data.Project
import com.blueprint.app.data.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProjectsUiState(
    val projects: List<Project> = emptyList(),
    val activeProjectId: String? = null,
    val isLoading: Boolean = true,
) {
    val activeProject: Project?
        get() = projects.firstOrNull { it.id == activeProjectId }
}

class MainViewModel(
    private val repository: ProjectRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val activeProjectIdFlow: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_ACTIVE_PROJECT_ID, null)

    val uiState: StateFlow<ProjectsUiState> =
        combine(
            repository.observeProjects(),
            activeProjectIdFlow,
        ) { projects, savedActiveId ->
            val resolvedActiveId = savedActiveId?.takeIf { id -> projects.any { it.id == id } }
                ?: projects.firstOrNull()?.id
            ProjectsUiState(
                projects = projects,
                activeProjectId = resolvedActiveId,
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProjectsUiState(isLoading = true),
        )

    fun createProject(name: String, onCreated: ((Project) -> Unit)? = null) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val created = repository.createProject(trimmed)
            savedStateHandle[KEY_ACTIVE_PROJECT_ID] = created.id
            onCreated?.invoke(created)
        }
    }

    fun renameProject(projectId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.renameProject(projectId, trimmed)
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            if (savedStateHandle.get<String>(KEY_ACTIVE_PROJECT_ID) == projectId) {
                savedStateHandle[KEY_ACTIVE_PROJECT_ID] = null
            }
        }
    }

    fun openProject(projectId: String) {
        savedStateHandle[KEY_ACTIVE_PROJECT_ID] = projectId
    }

    companion object {
        private const val KEY_ACTIVE_PROJECT_ID = "active_project_id"

        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as? BlueprintApp,
                ) { "BlueprintApp must be registered as android:name in AndroidManifest.xml" }
                return MainViewModel(
                    repository = app.container.projectRepository,
                    savedStateHandle = extras.createSavedStateHandle(),
                ) as T
            }
        }
    }
}
