package com.neocaptainnemo.cv.ui.common

import app.cash.turbine.test
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.CommonSection
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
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
            every { cvRepository.commons() } returns flowOf(sections)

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
            every { cvRepository.commons() } returns flowOf(emptyList())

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
            every { cvRepository.commons() } returns flow {
                throw RuntimeException("Network error")
            }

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
    })
