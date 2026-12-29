package com.neocaptainnemo.cv.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Contacts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ContactsUiState(
    val isLoading: Boolean = true,
    val header: ContactsHeader? = null,
    val sections: List<ContactSection> = emptyList(),
    val isError: Boolean = false
)

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val cvRepository: CvRepository,
    private val analyticsService: AnalyticsService
) : ViewModel() {

    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    fun retry() {
        loadContacts()
    }

    fun onContactClicked(type: ContactType) {
        analyticsService.log(type.analyticsEvent)
    }

    private fun loadContacts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ContactsUiState(isLoading = true)
            try {
                _uiState.value = cvRepository.contacts().toUiState()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = ContactsUiState(
                    isLoading = false,
                    header = null,
                    sections = emptyList(),
                    isError = true
                )
            }
        }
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
}
