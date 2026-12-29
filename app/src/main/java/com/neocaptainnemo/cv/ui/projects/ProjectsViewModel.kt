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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProjectsUiState(
    val isLoading: Boolean = true,
    val projects: List<Project> = emptyList(),
    val selectedFilter: Filter = Filter.ALL,
    val isEmpty: Boolean = false,
    val isError: Boolean = false
)

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    cvRepository: CvRepository,
    private val analyticsService: AnalyticsService
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(Filter.ALL)

    private val projectsResult = cvRepository.projects()
        .map { Result.success(it) }
        .catch { emit(Result.failure(it)) }

    val uiState: StateFlow<ProjectsUiState> = combine(
        projectsResult,
        selectedFilter
    ) { result, filter ->
        result.fold(
            onSuccess = { projects ->
                val filtered = filterProjects(projects, filter)
                ProjectsUiState(
                    isLoading = false,
                    projects = filtered,
                    selectedFilter = filter,
                    isEmpty = filtered.isEmpty(),
                    isError = false
                )
            },
            onFailure = {
                ProjectsUiState(
                    isLoading = false,
                    projects = emptyList(),
                    selectedFilter = filter,
                    isEmpty = true,
                    isError = true
                )
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ProjectsUiState()
    )

    fun selectFilter(filter: Filter) {
        selectedFilter.value = filter
    }

    fun onProjectClicked() {
        analyticsService.log(AnalyticsEvent.PROJECT_DETAILS_CLICKED)
    }

    private fun filterProjects(projects: List<Project>, filter: Filter): List<Project> =
        when (filter) {
            Filter.ALL -> projects
            Filter.ANDROID -> projects.filter { it.platform == Project.PLATFORM_ANDROID }
            Filter.IOS -> projects.filter { it.platform == Project.PLATFORM_IOS }
        }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
