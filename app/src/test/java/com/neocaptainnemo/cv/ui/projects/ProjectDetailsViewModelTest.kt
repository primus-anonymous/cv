package com.neocaptainnemo.cv.ui.projects

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.ui.navigation.CvRoute
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectDetailsViewModelTest :
    ShouldSpec({

        val cvRepository: CvRepository = mockk()
        val analyticsService: AnalyticsService = mockk(relaxed = true)
        lateinit var testDispatcher: TestDispatcher

        fun createViewModel(projectId: String = "id"): ProjectDetailsViewModel =
            ProjectDetailsViewModel(
                savedStateHandle = SavedStateHandle(
                    mapOf(CvRoute.ProjectDetails.ARG_PROJECT_ID to projectId)
                ),
                cvRepository = cvRepository,
                analyticsService = analyticsService
            )

        beforeTest {
            testDispatcher = StandardTestDispatcher()
            Dispatchers.setMain(testDispatcher)
        }

        afterTest {
            Dispatchers.resetMain()
            clearAllMocks()
        }

        should("emit loading then full project details on successful fetch") {
            val project = Project(
                name = "CV App",
                vendor = "Company",
                coverPic = "https://example.com/cover.png",
                webPic = "https://example.com/web.png",
                description = "Description",
                duties = "Duties",
                stack = "Kotlin, Compose",
                gitHub = "https://github.com/example/cv",
                storeUrl = "https://play.google.com/store/apps/details?id=cv",
                platform = Project.PLATFORM_ANDROID
            )
            coEvery { cvRepository.project("id") } returns project

            val viewModel = createViewModel("id")

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                val state = awaitItem()
                state.isLoading shouldBe false
                state.isError shouldBe false
                state.projectName shouldBe "CV App"
                state.company shouldBe "Company"
                state.coverPic shouldBe "https://example.com/cover.png"
                state.webPic shouldBe "https://example.com/web.png"
                state.description shouldBe "Description"
                state.duties shouldBe "Duties"
                state.stack shouldBe "Kotlin, Compose"
                state.gitHubUrl shouldBe "https://github.com/example/cv"
                state.storeUrl shouldBe "https://play.google.com/store/apps/details?id=cv"
                state.platformIconRes shouldBe R.drawable.ic_android
                state.hasStore shouldBe true
                state.hasGitHub shouldBe true
                state.hasDescription shouldBe true
                state.hasDuties shouldBe true
                state.hasStack shouldBe true
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("use apple icon for iOS project and hide empty store/github") {
            val project = Project(
                name = "iOS App",
                platform = Project.PLATFORM_IOS,
                storeUrl = "",
                gitHub = "  "
            )
            coEvery { cvRepository.project("ios_id") } returns project

            val viewModel = createViewModel("ios_id")

            viewModel.uiState.test {
                awaitItem()
                testDispatcher.scheduler.runCurrent()
                val state = awaitItem()
                state.platformIconRes shouldBe R.drawable.ic_apple
                state.hasStore shouldBe false
                state.hasGitHub shouldBe false
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit error state when project is not found") {
            coEvery { cvRepository.project("missing") } returns null

            val viewModel = createViewModel("missing")

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = false, isError = true)
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit error state on failed fetch") {
            coEvery { cvRepository.project("id") } throws RuntimeException("Error")

            val viewModel = createViewModel("id")

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = false, isError = true)
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("reload project when retry is called after error") {
            coEvery { cvRepository.project("id") } throws RuntimeException("Error")

            val viewModel = createViewModel("id")

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = false, isError = true)

                coEvery { cvRepository.project("id") } returns Project(name = "Recovered")
                viewModel.retry()
                testDispatcher.scheduler.runCurrent()

                awaitItem() shouldBe ProjectDetailsUiState(isLoading = true)
                val recovered = awaitItem()
                recovered.isLoading shouldBe false
                recovered.isError shouldBe false
                recovered.projectName shouldBe "Recovered"
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("format share text with only name") {
            val state = ProjectDetailsUiState(projectName = "Name")
            state.formatShareText("Project", "Code") shouldBe "Project Name"
        }

        should("format share text with store url") {
            val state = ProjectDetailsUiState(
                projectName = "Name",
                storeUrl = "www.some.com"
            )
            state.formatShareText("Project", "Code") shouldBe "Project Name www.some.com"
        }

        should("format share text with github url") {
            val state = ProjectDetailsUiState(
                projectName = "Name",
                gitHubUrl = "github.com"
            )
            state.formatShareText("Project", "Code") shouldBe "Project Name Code github.com"
        }

        should("format share text with store and github url") {
            val state = ProjectDetailsUiState(
                projectName = "Name",
                storeUrl = "www.some.com",
                gitHubUrl = "github.com"
            )
            state.formatShareText("Project", "Code") shouldBe
                "Project Name www.some.com Code github.com"
        }

        should("log analytics events for source code, store, and share clicks") {
            coEvery { cvRepository.project("id") } returns Project()
            val viewModel = createViewModel("id")

            viewModel.onSourceCodeClicked()
            viewModel.onStoreClicked()
            viewModel.onShareClicked()

            verify {
                analyticsService.log(AnalyticsEvent.PROJECT_CODE_CLICKED)
                analyticsService.log(AnalyticsEvent.PROJECT_STORE_CLICKED)
                analyticsService.log(AnalyticsEvent.PROJECT_SHARED_CLICKED)
            }
        }

        should("query empty id when SavedStateHandle has no projectId") {
            coEvery { cvRepository.project("") } returns null

            val viewModel = ProjectDetailsViewModel(
                savedStateHandle = SavedStateHandle(),
                cvRepository = cvRepository,
                analyticsService = analyticsService
            )

            viewModel.uiState.test {
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ProjectDetailsUiState(isLoading = false, isError = true)
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("hide blank description, duties, and stack sections") {
            val state = ProjectDetailsUiState(
                description = "  ",
                duties = "",
                stack = "\n"
            )
            state.hasDescription shouldBe false
            state.hasDuties shouldBe false
            state.hasStack shouldBe false
        }

        should("format share text without extra space when projectName is blank") {
            val state = ProjectDetailsUiState(
                projectName = "",
                storeUrl = "https://store.example.com"
            )
            state.formatShareText("Project", "Code") shouldBe "Project https://store.example.com"
        }
    })
