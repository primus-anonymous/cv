package com.neocaptainnemo.cv.ui.projects

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.LOADING_STATE_TAG
import com.neocaptainnemo.cv.ui.projects.compose.ProjectDetailsContent
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProjectDetailsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun loadingStateShowsProgressHidesActionsAndKeepsBackClickable() {
        var backClicked = false

        composeTestRule.setContent {
            CvTheme {
                ProjectDetailsContent(
                    uiState = ProjectDetailsUiState(isLoading = true),
                    onBackClicked = { backClicked = true },
                    onSourceCodeClicked = {},
                    onStoreClicked = {},
                    onShareClicked = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(LOADING_STATE_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(context.getString(R.string.action_share))
            .assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(context.getString(R.string.action_back))
            .assertIsDisplayed()
            .performClick()

        assertTrue(backClicked)
    }

    @Test
    fun errorStateShowsRetryHidesShareAndInvokesRetry() {
        var retried = false

        composeTestRule.setContent {
            CvTheme {
                ProjectDetailsContent(
                    uiState = ProjectDetailsUiState(isLoading = false, isError = true),
                    onBackClicked = {},
                    onSourceCodeClicked = {},
                    onStoreClicked = {},
                    onShareClicked = {},
                    onRetry = { retried = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(context.getString(R.string.action_share))
            .assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.action_retry))
            .assertIsDisplayed()
            .performClick()

        assertTrue(retried)
    }

    @Test
    fun fullContentRendersAllSectionsAndInvokesActionCallbacks() {
        var backClicked = false
        var shareClicked = false
        var storeClicked = false
        var codeClicked = false

        val uiState = ProjectDetailsUiState(
            isLoading = false,
            projectName = "CV App",
            company = "Acme Corp",
            description = "<b>Interactive</b> mobile CV",
            duties = "Architecture and UI",
            stack = "Kotlin, Compose, Hilt",
            gitHubUrl = "https://github.com/example/cv",
            storeUrl = "https://play.google.com/store/apps/details?id=com.example"
        )

        composeTestRule.setContent {
            CvTheme {
                ProjectDetailsContent(
                    uiState = uiState,
                    onBackClicked = { backClicked = true },
                    onSourceCodeClicked = { codeClicked = true },
                    onStoreClicked = { storeClicked = true },
                    onShareClicked = { shareClicked = true },
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("CV App").assertIsDisplayed()
        composeTestRule.onNodeWithText("Acme Corp").assertIsDisplayed()
        composeTestRule.onNodeWithText("Interactive mobile CV").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.duties)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Architecture and UI").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.stack)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Kotlin, Compose, Hilt").assertIsDisplayed()

        composeTestRule.onNodeWithText("https://github.com/example/cv")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(codeClicked)

        composeTestRule.onNodeWithContentDescription(context.getString(R.string.project))
            .assertIsDisplayed()
            .performClick()
        assertTrue(storeClicked)

        composeTestRule.onNodeWithContentDescription(context.getString(R.string.action_share))
            .assertIsDisplayed()
            .performClick()
        assertTrue(shareClicked)

        composeTestRule.onNodeWithContentDescription(context.getString(R.string.action_back))
            .assertIsDisplayed()
            .performClick()
        assertTrue(backClicked)
    }

    @Test
    fun optionalSectionsAndStoreFabAreHiddenWhenBlank() {
        val uiState = ProjectDetailsUiState(
            isLoading = false,
            projectName = "Minimal App",
            company = "",
            description = "",
            duties = "",
            stack = "",
            gitHubUrl = "",
            storeUrl = ""
        )

        composeTestRule.setContent {
            CvTheme {
                ProjectDetailsContent(
                    uiState = uiState,
                    onBackClicked = {},
                    onSourceCodeClicked = {},
                    onStoreClicked = {},
                    onShareClicked = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Minimal App").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.duties)).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.stack)).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.source_code))
            .assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(context.getString(R.string.project))
            .assertDoesNotExist()
    }
}
