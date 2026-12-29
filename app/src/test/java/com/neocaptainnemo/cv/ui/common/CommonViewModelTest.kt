package com.neocaptainnemo.cv.ui.common

import app.cash.turbine.test
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.CommonSection
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CommonViewModelTest :
    ShouldSpec({

        val cvRepository: CvRepository = mockk()
        lateinit var testDispatcher: TestDispatcher

        beforeTest {
            testDispatcher = StandardTestDispatcher()
            Dispatchers.setMain(testDispatcher)
        }

        afterTest {
            Dispatchers.resetMain()
            clearAllMocks()
        }

        should("emit loading then sections on successful fetch") {
            val sections = listOf(
                CommonSection(title = "Experience", description = "5+ years"),
                CommonSection(title = "Education", description = "CS")
            )
            coEvery { cvRepository.commons() } returns sections

            val viewModel = CommonViewModel(cvRepository)

            viewModel.uiState.test {
                awaitItem() shouldBe CommonUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe CommonUiState(
                    isLoading = false,
                    sections = sections,
                    isEmpty = false,
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit empty state when repository returns empty list") {
            coEvery { cvRepository.commons() } returns emptyList()

            val viewModel = CommonViewModel(cvRepository)

            viewModel.uiState.test {
                awaitItem() shouldBe CommonUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe CommonUiState(
                    isLoading = false,
                    sections = emptyList(),
                    isEmpty = true,
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit error state on failed fetch") {
            coEvery { cvRepository.commons() } throws RuntimeException("Network error")

            val viewModel = CommonViewModel(cvRepository)

            viewModel.uiState.test {
                awaitItem() shouldBe CommonUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe CommonUiState(
                    isLoading = false,
                    sections = emptyList(),
                    isEmpty = true,
                    isError = true
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("reload sections when retry is called after error") {
            val sections = listOf(CommonSection(title = "Experience", description = "5+ years"))
            coEvery { cvRepository.commons() } throws RuntimeException("Network error")

            val viewModel = CommonViewModel(cvRepository)

            viewModel.uiState.test {
                awaitItem() shouldBe CommonUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem().isError shouldBe true

                coEvery { cvRepository.commons() } returns sections
                viewModel.retry()
                testDispatcher.scheduler.runCurrent()

                awaitItem() shouldBe CommonUiState(isLoading = true)
                awaitItem() shouldBe CommonUiState(
                    isLoading = false,
                    sections = sections,
                    isEmpty = false,
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("cancel previous in-flight load when retry is called") {
            val firstCall = CompletableDeferred<List<CommonSection>>()
            val secondSections = listOf(CommonSection(title = "Latest", description = "Fresh"))
            var calls = 0
            coEvery { cvRepository.commons() } coAnswers {
                calls++
                if (calls == 1) firstCall.await() else secondSections
            }

            val viewModel = CommonViewModel(cvRepository)

            viewModel.uiState.test {
                awaitItem() shouldBe CommonUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()

                viewModel.retry()
                testDispatcher.scheduler.runCurrent()

                awaitItem() shouldBe CommonUiState(
                    isLoading = false,
                    sections = secondSections,
                    isEmpty = false,
                    isError = false
                )

                firstCall.complete(listOf(CommonSection(title = "Stale")))
                testDispatcher.scheduler.runCurrent()
                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }
        }
    })
