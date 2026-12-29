package com.neocaptainnemo.cv.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.CommonSection
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CommonUiState(
    val isLoading: Boolean = true,
    val sections: List<CommonSection> = emptyList(),
    val isEmpty: Boolean = false,
    val isError: Boolean = false
)

@HiltViewModel
class CommonViewModel @Inject constructor(private val cvRepository: CvRepository) : ViewModel() {

    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(CommonUiState())
    val uiState: StateFlow<CommonUiState> = _uiState.asStateFlow()

    init {
        loadCommons()
    }

    fun retry() {
        loadCommons()
    }

    private fun loadCommons() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = CommonUiState(isLoading = true)
            try {
                val sections = cvRepository.commons()
                _uiState.value = CommonUiState(
                    isLoading = false,
                    sections = sections,
                    isEmpty = sections.isEmpty(),
                    isError = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = CommonUiState(
                    isLoading = false,
                    sections = emptyList(),
                    isEmpty = true,
                    isError = true
                )
            }
        }
    }
}
