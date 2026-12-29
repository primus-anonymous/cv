package com.neocaptainnemo.cv.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.CommonSection
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CommonUiState(
    val isLoading: Boolean = true,
    val sections: List<CommonSection> = emptyList(),
    val isEmpty: Boolean = false,
    val isError: Boolean = false
)

@HiltViewModel
class CommonViewModel @Inject constructor(cvRepository: CvRepository) : ViewModel() {

    val uiState: StateFlow<CommonUiState> = cvRepository.commons()
        .map { sections ->
            CommonUiState(
                isLoading = false,
                sections = sections,
                isEmpty = sections.isEmpty(),
                isError = false
            )
        }
        .catch {
            emit(
                CommonUiState(
                    isLoading = false,
                    sections = emptyList(),
                    isEmpty = true,
                    isError = true
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CommonUiState()
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
