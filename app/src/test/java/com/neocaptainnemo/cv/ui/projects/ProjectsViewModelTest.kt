package com.neocaptainnemo.cv.ui.projects

import app.cash.turbine.test
import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Filter
import com.neocaptainnemo.cv.core.model.Project
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectsViewModelTest :
    ShouldSpec({

        val cvRepository: CvRepository = mockk()
        val analyticsService: AnalyticsService = mockk(relaxed = true)
        lateinit var testDispatcher: TestDispatcher

        val androidProject1 = Project(name = "App 1", platform = Project.PLATFORM_ANDROID)
        val iosProject = Project(name = "App 2", platform = Project.PLATFORM_IOS)
        val androidProject2 = Project(name = "App 3", platform = Project.PLATFORM_ANDROID)
        val allProjects = listOf(androidProject1, iosProject, androidProject2)

        beforeTest {
            testDispatcher = StandardTestDispatcher()
            Dispatchers.setMain(testDispatcher)
        }

        afterTest {
            Dispatchers.resetMain()
            clearAllMocks()
        }

        should("emit loading then projects on successful fetch") {
            every { cvRepository.projects() } returns flowOf(allProjects)

            val viewModel = ProjectsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectsUiState(
                    isLoading = false,
                    projects = allProjects,
                    selectedFilter = Filter.ALL,
                    isEmpty = false,
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit empty state when repository returns empty list") {
            every { cvRepository.projects() } returns flowOf(emptyList())

            val viewModel = ProjectsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectsUiState(
                    isLoading = false,
                    projects = emptyList(),
                    selectedFilter = Filter.ALL,
                    isEmpty = true,
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("filter projects reactively by platform") {
            every { cvRepository.projects() } returns flowOf(allProjects)

            val viewModel = ProjectsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() // initial loading
                testDispatcher.scheduler.runCurrent()
                awaitItem().projects shouldBe allProjects

                viewModel.selectFilter(Filter.ANDROID)
                testDispatcher.scheduler.runCurrent()
                val androidState = awaitItem()
                androidState.selectedFilter shouldBe Filter.ANDROID
                androidState.projects shouldBe listOf(androidProject1, androidProject2)

                viewModel.selectFilter(Filter.IOS)
                testDispatcher.scheduler.runCurrent()
                val iosState = awaitItem()
                iosState.selectedFilter shouldBe Filter.IOS
                iosState.projects shouldBe listOf(iosProject)

                viewModel.selectFilter(Filter.ALL)
                testDispatcher.scheduler.runCurrent()
                val allState = awaitItem()
                allState.selectedFilter shouldBe Filter.ALL
                allState.projects shouldBe allProjects

                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit error state on failed fetch") {
            every { cvRepository.projects() } returns flow { throw RuntimeException("Error") }

            val viewModel = ProjectsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectsUiState(
                    isLoading = false,
                    projects = emptyList(),
                    selectedFilter = Filter.ALL,
                    isEmpty = true,
                    isError = true
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("log analytics event when project is clicked") {
            every { cvRepository.projects() } returns flowOf(allProjects)
            val viewModel = ProjectsViewModel(cvRepository, analyticsService)

            viewModel.onProjectClicked()

            verify { analyticsService.log(AnalyticsEvent.PROJECT_DETAILS_CLICKED) }
        }
    })
