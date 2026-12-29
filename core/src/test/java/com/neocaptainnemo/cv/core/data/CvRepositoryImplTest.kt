package com.neocaptainnemo.cv.core.data

import com.google.android.gms.tasks.Tasks
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.neocaptainnemo.cv.core.locale.LocaleService
import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.core.model.Contacts
import com.neocaptainnemo.cv.core.model.CvResponse
import com.neocaptainnemo.cv.core.model.Project
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk

class CvRepositoryImplTest :
    ShouldSpec({

        val firebaseDatabase: FirebaseDatabase = mockk()
        val databaseReference: DatabaseReference = mockk()
        val localeService: LocaleService = mockk()

        lateinit var repository: CvRepositoryImpl

        fun stubFetch(response: CvResponse?) {
            val snapshot = mockk<DataSnapshot> {
                every { getValue(CvResponse::class.java) } returns response
            }
            every { databaseReference.get() } returns Tasks.forResult(snapshot)
        }

        beforeTest {
            every { firebaseDatabase.reference } returns databaseReference
            every { localeService.locale } returns LocaleService.LOCALE_RU
            repository = CvRepositoryImpl(firebaseDatabase, localeService)
        }

        afterTest {
            clearAllMocks()
        }

        should("resolve localized strings with English and raw key fallbacks for projects") {
            val response = CvResponse().apply {
                projects = arrayListOf(
                    Project(
                        name = "proj_name",
                        description = "proj_desc",
                        duties = "raw_duties",
                        platform = Project.PLATFORM_ANDROID
                    )
                )
                resources = hashMapOf(
                    "ru" to mapOf("proj_name" to "Проект"),
                    "en" to mapOf(
                        "proj_name" to "Project",
                        "proj_desc" to "English description"
                    )
                )
            }
            stubFetch(response)

            val projects = repository.projects()

            projects.size shouldBe 1
            projects[0].name shouldBe "Проект"
            projects[0].description shouldBe "English description"
            projects[0].duties shouldBe "raw_duties"
        }

        should("find project by id and return null when absent") {
            val response = CvResponse().apply {
                projects = arrayListOf(
                    Project(name = "Alpha", platform = Project.PLATFORM_ANDROID)
                )
            }
            stubFetch(response)

            repository.project("Alpha_android")?.name shouldBe "Alpha"
            repository.project("non_existent") shouldBe null
        }

        should("resolve localized contacts") {
            val response = CvResponse().apply {
                contacts = Contacts(
                    name = "name_key",
                    profession = "prof_key",
                    cvUrl = "cv_key",
                    email = "test@example.com"
                )
                resources = hashMapOf(
                    "ru" to mapOf(
                        "name_key" to "Василий",
                        "prof_key" to "Разработчик",
                        "cv_key" to "https://example.com/cv_ru.pdf"
                    )
                )
            }
            stubFetch(response)

            val contacts = repository.contacts()

            contacts.name shouldBe "Василий"
            contacts.profession shouldBe "Разработчик"
            contacts.cvUrl shouldBe "https://example.com/cv_ru.pdf"
            contacts.email shouldBe "test@example.com"
        }

        should("resolve localized common sections") {
            val response = CvResponse().apply {
                common = CvResponse.Common().apply {
                    sections = arrayListOf(
                        CommonSection(title = "title_key", description = "desc_key")
                    )
                }
                resources = hashMapOf(
                    "ru" to mapOf("title_key" to "Опыт", "desc_key" to "Описание")
                )
            }
            stubFetch(response)

            val sections = repository.commons()

            sections shouldBe listOf(CommonSection(title = "Опыт", description = "Описание"))
        }

        should("propagate Firebase error") {
            val dbException = DatabaseException("Permission denied")
            every { databaseReference.get() } returns Tasks.forException(dbException)

            shouldThrow<DatabaseException> {
                repository.commons()
            } shouldBe dbException
        }

        should("throw IllegalStateException when snapshot value is null") {
            stubFetch(null)

            shouldThrow<IllegalStateException> {
                repository.commons()
            }
        }

        should("return default Contacts when contacts node is null") {
            stubFetch(CvResponse().apply { contacts = null })

            repository.contacts() shouldBe Contacts()
        }

        should("return empty list when common node is null") {
            stubFetch(CvResponse().apply { common = null })

            repository.commons() shouldBe emptyList()
        }

        should("preserve null fields in project when keys are null") {
            val response = CvResponse().apply {
                projects = arrayListOf(
                    Project(name = null, description = null, duties = null)
                )
                resources = hashMapOf("ru" to mapOf("any" to "value"))
            }
            stubFetch(response)

            val project = repository.projects().first()

            project.name shouldBe null
            project.description shouldBe null
            project.duties shouldBe null
        }

        should("fall back to English strings for contacts when Russian keys are missing") {
            val response = CvResponse().apply {
                contacts = Contacts(
                    name = "name_key",
                    profession = "prof_key",
                    cvUrl = "cv_key"
                )
                resources = hashMapOf(
                    "ru" to mapOf("name_key" to "Василий"),
                    "en" to mapOf(
                        "name_key" to "Vasilii",
                        "prof_key" to "Developer",
                        "cv_key" to "https://example.com/cv_en.pdf"
                    )
                )
            }
            stubFetch(response)

            val contacts = repository.contacts()

            contacts.name shouldBe "Василий"
            contacts.profession shouldBe "Developer"
            contacts.cvUrl shouldBe "https://example.com/cv_en.pdf"
        }
    })
