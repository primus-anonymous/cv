package com.neocaptainnemo.cv.ui.projects

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.model.Filter
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.compose.LOADING_STATE_TAG
import com.neocaptainnemo.cv.ui.projects.compose.ProjectsContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProjectsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun loadingStateDisplaysCircularProgress() {
        composeTestRule.setContent {
            CvTheme {
                ProjectsContent(
                    uiState = ProjectsUiState(isLoading = true),
                    onFilterSelected = {},
                    onProjectClicked = {},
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
                ProjectsContent(
                    uiState = ProjectsUiState(isLoading = false, isEmpty = true),
                    onFilterSelected = {},
                    onProjectClicked = {},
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
                ProjectsContent(
                    uiState = ProjectsUiState(isLoading = false, isError = true),
                    onFilterSelected = {},
                    onProjectClicked = {},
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
    fun projectCardDisplaysAndInvokesClickCallback() {
        val project1 = Project(name = "Android App", platform = Project.PLATFORM_ANDROID)
        val project2 = Project(name = "iOS App", platform = Project.PLATFORM_IOS)
        var clicked: Project? = null

        composeTestRule.setContent {
            CvTheme {
                ProjectsContent(
                    uiState = ProjectsUiState(
                        isLoading = false,
                        projects = listOf(project1, project2)
                    ),
                    onFilterSelected = {},
                    onProjectClicked = { clicked = it },
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Android App").assertIsDisplayed().performClick()
        assertEquals(project1, clicked)
    }

    @Test
    fun filterMenuSelectsFilter() {
        var selectedFilter: Filter? = null

        composeTestRule.setContent {
            CvTheme {
                ProjectsContent(
                    uiState = ProjectsUiState(isLoading = false, selectedFilter = Filter.ALL),
                    onFilterSelected = { selectedFilter = it },
                    onProjectClicked = {},
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(context.getString(R.string.action_filters))
            .performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.action_android))
            .assertIsDisplayed()
            .performClick()

        assertEquals(Filter.ANDROID, selectedFilter)
    }
}
