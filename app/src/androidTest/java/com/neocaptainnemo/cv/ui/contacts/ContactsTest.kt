package com.neocaptainnemo.cv.ui.contacts

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.LOADING_STATE_TAG
import com.neocaptainnemo.cv.ui.contacts.compose.CONTACTS_HEADER_SEMANTICS_NAME
import com.neocaptainnemo.cv.ui.contacts.compose.CONTACTS_HEADER_SEMANTICS_PROF
import com.neocaptainnemo.cv.ui.contacts.compose.CONTACTS_ITEM_SEMANTICS_ROW
import com.neocaptainnemo.cv.ui.contacts.compose.ContactsContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ContactsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun loadingStateDisplaysCircularProgress() {
        composeTestRule.setContent {
            CvTheme {
                ContactsContent(
                    uiState = ContactsUiState(isLoading = true),
                    onContactClicked = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(LOADING_STATE_TAG).assertIsDisplayed()
    }

    @Test
    fun emptyStateDisplaysEmptyMessage() {
        composeTestRule.setContent {
            CvTheme {
                ContactsContent(
                    uiState = ContactsUiState(
                        isLoading = false,
                        header = null,
                        sections = emptyList()
                    ),
                    onContactClicked = {}
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.empty)).assertIsDisplayed()
    }

    @Test
    fun nameAndProfessionVisible() {
        val uiState = ContactsUiState(
            isLoading = false,
            header = ContactsHeader(
                image = "",
                name = "Name",
                profession = "Profession"
            )
        )

        composeTestRule.setContent {
            CvTheme {
                ContactsContent(
                    uiState = uiState,
                    onContactClicked = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(CONTACTS_HEADER_SEMANTICS_NAME)
            .assertTextEquals("Name")
        composeTestRule.onNodeWithTag(CONTACTS_HEADER_SEMANTICS_PROF)
            .assertTextEquals("Profession")
    }

    @Test
    fun phoneClickable() {
        val itemValue = "+1234567890"
        val section = ContactSection(
            type = ContactType.PHONE,
            title = R.string.action_phone,
            subTitle = R.string.tap_to_call,
            img = R.drawable.ic_call,
            value = itemValue
        )
        var clicked: ContactSection? = null

        composeTestRule.setContent {
            CvTheme {
                ContactsContent(
                    uiState = ContactsUiState(
                        isLoading = false,
                        sections = listOf(section)
                    ),
                    onContactClicked = { clicked = it }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.action_phone)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("$CONTACTS_ITEM_SEMANTICS_ROW$itemValue")
            .performClick()

        assertEquals(section, clicked)
    }

    @Test
    fun errorStateShowsRetryAndInvokesCallback() {
        var retried = false

        composeTestRule.setContent {
            CvTheme {
                ContactsContent(
                    uiState = ContactsUiState(isLoading = false, isError = true),
                    onContactClicked = {},
                    onRetry = { retried = true }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.error_loading_data))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.action_retry))
            .assertIsDisplayed()
            .performClick()

        assertEquals(true, retried)
    }
}
