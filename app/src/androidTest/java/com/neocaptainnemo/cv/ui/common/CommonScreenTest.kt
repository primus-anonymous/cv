package com.neocaptainnemo.cv.ui.common

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.ui.common.compose.CommonContent
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.LOADING_STATE_TAG
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CommonScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun loadingStateDisplaysCircularProgress() {
        composeTestRule.setContent {
            CvTheme {
                CommonContent(
                    uiState = CommonUiState(isLoading = true),
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(LOADING_STATE_TAG).assertIsDisplayed()
    }

    @Test
    fun emptyStateDisplaysEmptyMessage() {
        composeTestRule.setContent {
            CvTheme {
                CommonContent(
                    uiState = CommonUiState(isLoading = false, isEmpty = true),
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.empty)).assertIsDisplayed()
    }

    @Test
    fun errorStateDisplaysRetryAndInvokesCallback() {
        var retried = false

        composeTestRule.setContent {
            CvTheme {
                CommonContent(
                    uiState = CommonUiState(isLoading = false, isError = true),
                    onRetry = { retried = true }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.error_loading_data))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.action_retry))
            .assertIsDisplayed()
            .performClick()

        assertTrue(retried)
    }

    @Test
    fun contentDisplaysSectionsAndParsesHtml() {
        val sections = listOf(
            CommonSection(
                title = "Experience",
                description = "<b>Senior</b> Android Developer"
            ),
            CommonSection(
                title = "Education",
                description = "Computer Science"
            )
        )

        composeTestRule.setContent {
            CvTheme {
                CommonContent(
                    uiState = CommonUiState(isLoading = false, sections = sections),
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Experience").assertIsDisplayed()
        composeTestRule.onNodeWithText("Senior Android Developer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Education").assertIsDisplayed()
        composeTestRule.onNodeWithText("Computer Science").assertIsDisplayed()
    }
}
