package com.neocaptainnemo.cv.ui.contacts

import app.cash.turbine.test
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.model.Contacts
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
class ContactsViewModelTest :
    ShouldSpec({

        val cvRepository: CvRepository = mockk()
        val analyticsService: AnalyticsService = mockk(relaxed = true)
        lateinit var testDispatcher: TestDispatcher

        val fullContacts = Contacts(
            name = "Name",
            profession = "Mobile Developer",
            userPic = "https://example.com/pic.jpg",
            phone = "+1234567890",
            telegram = "telegram_user",
            email = "email@example.com",
            github = "https://github.com/user",
            cvUrl = "https://example.com/cv.pdf"
        )

        val expectedHeader = ContactsHeader(
            image = "https://example.com/pic.jpg",
            name = "Name",
            profession = "Mobile Developer"
        )

        val phoneSection = ContactSection(
            type = ContactType.PHONE,
            title = R.string.action_phone,
            subTitle = R.string.tap_to_call,
            img = R.drawable.ic_call,
            value = "+1234567890"
        )
        val telegramSection = ContactSection(
            type = ContactType.TELEGRAM,
            title = R.string.action_telegram,
            subTitle = R.string.tap_to_open_telegram,
            img = R.drawable.ic_telegram,
            value = "telegram_user"
        )
        val emailSection = ContactSection(
            type = ContactType.EMAIL,
            title = R.string.action_email,
            subTitle = R.string.tap_to_send_email,
            img = R.drawable.ic_email,
            value = "email@example.com"
        )
        val githubSection = ContactSection(
            type = ContactType.GIT_HUB,
            title = R.string.action_github,
            subTitle = R.string.tap_to_view_github,
            img = R.drawable.ic_github,
            value = "https://github.com/user"
        )
        val cvSection = ContactSection(
            type = ContactType.CV,
            title = R.string.action_cv,
            subTitle = R.string.tap_to_save_cv,
            img = R.drawable.ic_cv,
            value = "https://example.com/cv.pdf"
        )

        beforeTest {
            testDispatcher = StandardTestDispatcher()
            Dispatchers.setMain(testDispatcher)
        }

        afterTest {
            Dispatchers.resetMain()
            clearAllMocks()
        }

        should("emit loading then all sections on successful fetch") {
            coEvery { cvRepository.contacts() } returns fullContacts

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ContactsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ContactsUiState(
                    isLoading = false,
                    header = expectedHeader,
                    sections = listOf(
                        phoneSection,
                        telegramSection,
                        emailSection,
                        githubSection,
                        cvSection
                    ),
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("omit email when null or blank") {
            coEvery { cvRepository.contacts() } returns fullContacts.copy(email = "   ")

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem()
                testDispatcher.scheduler.runCurrent()
                awaitItem().sections shouldBe listOf(
                    phoneSection,
                    telegramSection,
                    githubSection,
                    cvSection
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("omit phone when null") {
            coEvery { cvRepository.contacts() } returns fullContacts.copy(phone = null)

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem()
                testDispatcher.scheduler.runCurrent()
                awaitItem().sections shouldBe listOf(
                    telegramSection,
                    emailSection,
                    githubSection,
                    cvSection
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("omit cv when null") {
            coEvery { cvRepository.contacts() } returns fullContacts.copy(cvUrl = null)

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem()
                testDispatcher.scheduler.runCurrent()
                awaitItem().sections shouldBe listOf(
                    phoneSection,
                    telegramSection,
                    emailSection,
                    githubSection
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("omit github when null") {
            coEvery { cvRepository.contacts() } returns fullContacts.copy(github = null)

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem()
                testDispatcher.scheduler.runCurrent()
                awaitItem().sections shouldBe listOf(
                    phoneSection,
                    telegramSection,
                    emailSection,
                    cvSection
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("omit telegram when null") {
            coEvery { cvRepository.contacts() } returns fullContacts.copy(telegram = null)

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem()
                testDispatcher.scheduler.runCurrent()
                awaitItem().sections shouldBe listOf(
                    phoneSection,
                    emailSection,
                    githubSection,
                    cvSection
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("emit error state on failed fetch") {
            coEvery { cvRepository.contacts() } throws RuntimeException("Error")

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ContactsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ContactsUiState(
                    isLoading = false,
                    header = null,
                    sections = emptyList(),
                    isError = true
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("reload contacts when retry is called after error") {
            coEvery { cvRepository.contacts() } throws RuntimeException("Error")

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ContactsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem().isError shouldBe true

                coEvery { cvRepository.contacts() } returns fullContacts
                viewModel.retry()
                testDispatcher.scheduler.runCurrent()

                awaitItem() shouldBe ContactsUiState(isLoading = true)
                val recovered = awaitItem()
                recovered.isLoading shouldBe false
                recovered.isError shouldBe false
                recovered.header shouldBe expectedHeader
                cancelAndIgnoreRemainingEvents()
            }
        }

        should("log matching analytics event when contact is clicked") {
            coEvery { cvRepository.contacts() } returns fullContacts
            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.onContactClicked(ContactType.EMAIL)
            viewModel.onContactClicked(ContactType.PHONE)
            viewModel.onContactClicked(ContactType.GIT_HUB)
            viewModel.onContactClicked(ContactType.CV)
            viewModel.onContactClicked(ContactType.TELEGRAM)

            verify {
                analyticsService.log(AnalyticsEvent.EMAIL_CLICKED)
                analyticsService.log(AnalyticsEvent.PHONE_CLICKED)
                analyticsService.log(AnalyticsEvent.GIT_HUB_CLICKED)
                analyticsService.log(AnalyticsEvent.CV_CLICKED)
                analyticsService.log(AnalyticsEvent.TELEGRAM_CLICKED)
            }
        }

        should("omit all blank contact fields and return empty sections") {
            val blankContacts = Contacts(
                name = null,
                profession = null,
                userPic = null,
                phone = " ",
                telegram = "",
                email = "\t",
                github = "",
                cvUrl = "   "
            )
            coEvery { cvRepository.contacts() } returns blankContacts

            val viewModel = ContactsViewModel(cvRepository, analyticsService)

            viewModel.uiState.test {
                awaitItem() shouldBe ContactsUiState(isLoading = true)
                testDispatcher.scheduler.runCurrent()
                awaitItem() shouldBe ContactsUiState(
                    isLoading = false,
                    header = ContactsHeader(image = "", name = "", profession = ""),
                    sections = emptyList(),
                    isError = false
                )
                cancelAndIgnoreRemainingEvents()
            }
        }
    })
