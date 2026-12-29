package com.neocaptainnemo.cv.ui.projects

import androidx.annotation.DrawableRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.ui.navigation.CvRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProjectDetailsUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val projectName: String = "",
    val company: String = "",
    val coverPic: String = "",
    val webPic: String = "",
    val description: String = "",
    val duties: String = "",
    val stack: String = "",
    val gitHubUrl: String = "",
    val storeUrl: String = "",
    @DrawableRes val platformIconRes: Int = R.drawable.ic_android
) {
    val hasDescription: Boolean get() = description.isNotBlank()
    val hasDuties: Boolean get() = duties.isNotBlank()
    val hasStack: Boolean get() = stack.isNotBlank()
    val hasGitHub: Boolean get() = gitHubUrl.isNotBlank()
    val hasStore: Boolean get() = storeUrl.isNotBlank()

    fun formatShareText(projectLabel: String, codeLabel: String): String = buildString {
        append(projectLabel)
        if (projectName.isNotBlank()) {
            append(' ')
            append(projectName)
        }
        if (hasStore) {
            append(' ')
            append(storeUrl)
        }
        if (hasGitHub) {
            append(' ')
            append(codeLabel)
            append(' ')
            append(gitHubUrl)
        }
    }
}

@HiltViewModel
class ProjectDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cvRepository: CvRepository,
    private val analyticsService: AnalyticsService
) : ViewModel() {

    private var loadJob: Job? = null

    private val projectId: String = savedStateHandle.get<String>(
        CvRoute.ProjectDetails.ARG_PROJECT_ID
    ).orEmpty()

    private val _uiState = MutableStateFlow(ProjectDetailsUiState())
    val uiState: StateFlow<ProjectDetailsUiState> = _uiState.asStateFlow()

    init {
        loadProject()
    }

    fun retry() {
        loadProject()
    }

    fun onSourceCodeClicked() {
        analyticsService.log(AnalyticsEvent.PROJECT_CODE_CLICKED)
    }

    fun onStoreClicked() {
        analyticsService.log(AnalyticsEvent.PROJECT_STORE_CLICKED)
    }

    fun onShareClicked() {
        analyticsService.log(AnalyticsEvent.PROJECT_SHARED_CLICKED)
    }

    private fun loadProject() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ProjectDetailsUiState(isLoading = true)
            try {
                val project = cvRepository.project(projectId)
                _uiState.value = project?.toUiState()
                    ?: ProjectDetailsUiState(isLoading = false, isError = true)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = ProjectDetailsUiState(isLoading = false, isError = true)
            }
        }
    }

    private fun Project.toUiState(): ProjectDetailsUiState = ProjectDetailsUiState(
        isLoading = false,
        isError = false,
        projectName = name.orEmpty(),
        company = vendor.orEmpty(),
        coverPic = coverPic.orEmpty(),
        webPic = webPic.orEmpty(),
        description = description.orEmpty(),
        duties = duties.orEmpty(),
        stack = stack.orEmpty(),
        gitHubUrl = gitHub.orEmpty(),
        storeUrl = storeUrl.orEmpty(),
        platformIconRes = if (platform == Project.PLATFORM_ANDROID) {
            R.drawable.ic_android
        } else {
            R.drawable.ic_apple
        }
    )
}
