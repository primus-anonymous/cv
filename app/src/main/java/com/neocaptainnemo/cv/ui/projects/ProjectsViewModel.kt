package com.neocaptainnemo.cv.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Filter
import com.neocaptainnemo.cv.core.model.Project
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProjectsUiState(
    val isLoading: Boolean = true,
    val projects: List<Project> = emptyList(),
    val selectedFilter: Filter = Filter.ALL,
    val isEmpty: Boolean = false,
    val isError: Boolean = false
)

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    private val cvRepository: CvRepository,
    private val analyticsService: AnalyticsService
) : ViewModel() {

    private var loadJob: Job? = null
    private var allProjects: List<Project> = emptyList()

    private val _uiState = MutableStateFlow(ProjectsUiState())
    val uiState: StateFlow<ProjectsUiState> = _uiState.asStateFlow()

    init {
        loadProjects()
    }

    fun retry() {
        loadProjects()
    }

    fun selectFilter(filter: Filter) {
        _uiState.update { current ->
            if (current.isLoading || current.isError) {
                current.copy(selectedFilter = filter)
            } else {
                val filtered = filterProjects(allProjects, filter)
                current.copy(
                    projects = filtered,
                    selectedFilter = filter,
                    isEmpty = filtered.isEmpty()
                )
            }
        }
    }

    fun onProjectClicked() {
        analyticsService.log(AnalyticsEvent.PROJECT_DETAILS_CLICKED)
    }

    private fun loadProjects() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { current ->
                ProjectsUiState(
                    isLoading = true,
                    selectedFilter = current.selectedFilter
                )
            }
            try {
                allProjects = cvRepository.projects()
                _uiState.update { current ->
                    val filtered = filterProjects(allProjects, current.selectedFilter)
                    ProjectsUiState(
                        isLoading = false,
                        projects = filtered,
                        selectedFilter = current.selectedFilter,
                        isEmpty = filtered.isEmpty(),
                        isError = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { current ->
                    ProjectsUiState(
                        isLoading = false,
                        projects = emptyList(),
                        selectedFilter = current.selectedFilter,
                        isEmpty = true,
                        isError = true
                    )
                }
            }
        }
    }

    private fun filterProjects(projects: List<Project>, filter: Filter): List<Project> =
        when (filter) {
            Filter.ALL -> projects
            Filter.ANDROID -> projects.filter { it.platform == Project.PLATFORM_ANDROID }
            Filter.IOS -> projects.filter { it.platform == Project.PLATFORM_IOS }
        }
}
