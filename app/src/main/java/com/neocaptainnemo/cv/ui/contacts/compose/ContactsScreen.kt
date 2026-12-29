package com.neocaptainnemo.cv.ui.contacts.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.EmptyState
import com.neocaptainnemo.cv.ui.compose.ErrorState
import com.neocaptainnemo.cv.ui.compose.LoadingState
import com.neocaptainnemo.cv.ui.contacts.ContactSection
import com.neocaptainnemo.cv.ui.contacts.ContactType
import com.neocaptainnemo.cv.ui.contacts.ContactsHeader
import com.neocaptainnemo.cv.ui.contacts.ContactsUiState
import com.neocaptainnemo.cv.ui.contacts.ContactsViewModel
import com.neocaptainnemo.cv.ui.util.dialPhone
import com.neocaptainnemo.cv.ui.util.openEmail
import com.neocaptainnemo.cv.ui.util.openTelegram
import com.neocaptainnemo.cv.ui.util.openUrl

@Composable
fun ContactsScreen(viewModel: ContactsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ContactsContent(
        uiState = uiState,
        onContactClicked = { contact ->
            when (contact.type) {
                ContactType.EMAIL -> context.openEmail(contact.value)
                ContactType.PHONE -> context.dialPhone(contact.value)
                ContactType.GIT_HUB -> context.openUrl(contact.value)
                ContactType.CV -> context.openUrl(contact.value)
                ContactType.TELEGRAM -> context.openTelegram(contact.value)
            }
            viewModel.onContactClicked(contact.type)
        },
        onRetry = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsContent(
    uiState: ContactsUiState,
    onContactClicked: ContactItemClicked,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(text = stringResource(id = R.string.title_contacts))
            }
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> LoadingState()
                uiState.isError -> ErrorState(onRetry = onRetry)
                uiState.header == null && uiState.sections.isEmpty() -> EmptyState()
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            bottom = dimensionResource(id = R.dimen.app_default_margin)
                        )
                    ) {
                        uiState.header?.let { header ->
                            item(key = "contacts_header") {
                                ContactHeader(
                                    header = header,
                                    modifier = Modifier.padding(
                                        bottom = dimensionResource(id = R.dimen.app_half_margin)
                                    )
                                )
                            }
                        }

                        items(
                            items = uiState.sections,
                            key = { it.type }
                        ) { section ->
                            ContactItem(
                                contact = section,
                                onItemClicked = onContactClicked
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewContactsContent() {
    CvTheme {
        ContactsContent(
            uiState = ContactsUiState(
                isLoading = false,
                header = ContactsHeader(
                    image = "",
                    name = "Jane Doe",
                    profession = "Mobile Developer"
                ),
                sections = listOf(
                    ContactSection(
                        type = ContactType.EMAIL,
                        title = R.string.action_email,
                        subTitle = R.string.tap_to_send_email,
                        img = R.drawable.ic_email,
                        value = "jane@example.com"
                    )
                )
            ),
            onContactClicked = {}
        )
    }
}
