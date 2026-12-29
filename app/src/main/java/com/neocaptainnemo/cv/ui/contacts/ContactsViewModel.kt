package com.neocaptainnemo.cv.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Contacts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ContactsUiState(
    val isLoading: Boolean = true,
    val header: ContactsHeader? = null,
    val sections: List<ContactSection> = emptyList(),
    val isError: Boolean = false
)

@HiltViewModel
class ContactsViewModel @Inject constructor(
    cvRepository: CvRepository,
    private val analyticsService: AnalyticsService
) : ViewModel() {

    val uiState: StateFlow<ContactsUiState> = cvRepository.contacts()
        .map { contacts -> contacts.toUiState() }
        .catch {
            emit(
                ContactsUiState(
                    isLoading = false,
                    header = null,
                    sections = emptyList(),
                    isError = true
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ContactsUiState()
        )

    fun onContactClicked(type: ContactType) {
        analyticsService.log(type.analyticsEvent)
    }

    private fun Contacts.toUiState(): ContactsUiState {
        val header = ContactsHeader(
            image = userPic.orEmpty(),
            name = name.orEmpty(),
            profession = profession.orEmpty()
        )

        val sections = buildList {
            phone?.takeIf { it.isNotBlank() }?.let {
                add(
                    ContactSection(
                        type = ContactType.PHONE,
                        title = R.string.action_phone,
                        subTitle = R.string.tap_to_call,
                        img = R.drawable.ic_call,
                        value = it
                    )
                )
            }
            telegram?.takeIf { it.isNotBlank() }?.let {
                add(
                    ContactSection(
                        type = ContactType.TELEGRAM,
                        title = R.string.action_telegram,
                        subTitle = R.string.tap_to_open_telegram,
                        img = R.drawable.ic_telegram,
                        value = it
                    )
                )
            }
            email?.takeIf { it.isNotBlank() }?.let {
                add(
                    ContactSection(
                        type = ContactType.EMAIL,
                        title = R.string.action_email,
                        subTitle = R.string.tap_to_send_email,
                        img = R.drawable.ic_email,
                        value = it
                    )
                )
            }
            github?.takeIf { it.isNotBlank() }?.let {
                add(
                    ContactSection(
                        type = ContactType.GIT_HUB,
                        title = R.string.action_github,
                        subTitle = R.string.tap_to_view_github,
                        img = R.drawable.ic_github,
                        value = it
                    )
                )
            }
            cvUrl?.takeIf { it.isNotBlank() }?.let {
                add(
                    ContactSection(
                        type = ContactType.CV,
                        title = R.string.action_cv,
                        subTitle = R.string.tap_to_save_cv,
                        img = R.drawable.ic_cv,
                        value = it
                    )
                )
            }
        }

        return ContactsUiState(
            isLoading = false,
            header = header,
            sections = sections,
            isError = false
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
