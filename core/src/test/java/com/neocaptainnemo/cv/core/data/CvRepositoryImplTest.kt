package com.neocaptainnemo.cv.core.data

import app.cash.turbine.test
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.neocaptainnemo.cv.core.locale.LocaleService
import com.neocaptainnemo.cv.core.model.CommonResponse
import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.core.model.Contacts
import com.neocaptainnemo.cv.core.model.ContactsResponse
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.core.model.ProjectsResponse
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.first

class CvRepositoryImplTest :
    ShouldSpec({

        val firebaseDatabase: FirebaseDatabase = mockk()
        val databaseReference: DatabaseReference = mockk(relaxed = true)
        val localeService: LocaleService = mockk()

        lateinit var repository: CvRepositoryImpl

        beforeTest {
            every { firebaseDatabase.reference } returns databaseReference
            every { localeService.locale } returns LocaleService.LOCALE_RU
            repository = CvRepositoryImpl(firebaseDatabase, localeService)
        }

        afterTest {
            clearAllMocks()
        }

        should("resolve localized strings with English and raw key fallbacks for projects") {
            val listenerSlot = slot<ValueEventListener>()
            every { databaseReference.addValueEventListener(capture(listenerSlot)) } answers {
                val response = ProjectsResponse().apply {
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
                val snapshot = mockk<DataSnapshot> {
                    every { getValue(ProjectsResponse::class.java) } returns response
                }
                listenerSlot.captured.onDataChange(snapshot)
                listenerSlot.captured
            }

            val projects = repository.projects().first()

            projects.size shouldBe 1
            projects[0].name shouldBe "Проект"
            projects[0].description shouldBe "English description"
            projects[0].duties shouldBe "raw_duties"
            verify { databaseReference.removeEventListener(listenerSlot.captured) }
        }

        should("find project by id and return null when absent") {
            val listenerSlot = slot<ValueEventListener>()
            every { databaseReference.addValueEventListener(capture(listenerSlot)) } answers {
                val response = ProjectsResponse().apply {
                    projects = arrayListOf(
                        Project(name = "Alpha", platform = Project.PLATFORM_ANDROID)
                    )
                }
                val snapshot = mockk<DataSnapshot> {
                    every { getValue(ProjectsResponse::class.java) } returns response
                }
                listenerSlot.captured.onDataChange(snapshot)
                listenerSlot.captured
            }

            repository.project("Alpha_android").first()?.name shouldBe "Alpha"
            repository.project("non_existent").first() shouldBe null
        }

        should("resolve localized contacts") {
            val listenerSlot = slot<ValueEventListener>()
            every { databaseReference.addValueEventListener(capture(listenerSlot)) } answers {
                val response = ContactsResponse().apply {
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
                val snapshot = mockk<DataSnapshot> {
                    every { getValue(ContactsResponse::class.java) } returns response
                }
                listenerSlot.captured.onDataChange(snapshot)
                listenerSlot.captured
            }

            val contacts = repository.contacts().first()

            contacts.name shouldBe "Василий"
            contacts.profession shouldBe "Разработчик"
            contacts.cvUrl shouldBe "https://example.com/cv_ru.pdf"
            contacts.email shouldBe "test@example.com"
        }

        should("resolve localized common sections") {
            val listenerSlot = slot<ValueEventListener>()
            every { databaseReference.addValueEventListener(capture(listenerSlot)) } answers {
                val response = CommonResponse().apply {
                    common = CommonResponse.Common().apply {
                        sections = arrayListOf(
                            CommonSection(title = "title_key", description = "desc_key")
                        )
                    }
                    resources = hashMapOf(
                        "ru" to mapOf("title_key" to "Опыт", "desc_key" to "Описание")
                    )
                }
                val snapshot = mockk<DataSnapshot> {
                    every { getValue(CommonResponse::class.java) } returns response
                }
                listenerSlot.captured.onDataChange(snapshot)
                listenerSlot.captured
            }

            val sections = repository.commons().first()

            sections shouldBe listOf(CommonSection(title = "Опыт", description = "Описание"))
        }

        should("close flow with exception when Firebase cancels listener") {
            val listenerSlot = slot<ValueEventListener>()
            val dbException = DatabaseException("Permission denied")
            val dbError = mockk<DatabaseError> {
                every { toException() } returns dbException
            }
            every { databaseReference.addValueEventListener(capture(listenerSlot)) } answers {
                listenerSlot.captured.onCancelled(dbError)
                listenerSlot.captured
            }

            repository.commons().test {
                awaitError() shouldBe dbException
            }
        }

        should("close flow with IllegalStateException when snapshot value is null") {
            val listenerSlot = slot<ValueEventListener>()
            every { databaseReference.addValueEventListener(capture(listenerSlot)) } answers {
                val snapshot = mockk<DataSnapshot> {
                    every { getValue(CommonResponse::class.java) } returns null
                }
                listenerSlot.captured.onDataChange(snapshot)
                listenerSlot.captured
            }

            repository.commons().test {
                awaitError().shouldBeInstanceOf<IllegalStateException>()
            }
        }
    })
