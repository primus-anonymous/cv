package com.neocaptainnemo.cv.core.data

import com.google.firebase.database.FirebaseDatabase
import com.neocaptainnemo.cv.core.locale.LocaleService
import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.core.model.Contacts
import com.neocaptainnemo.cv.core.model.CvResponse
import com.neocaptainnemo.cv.core.model.Project
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

internal class CvRepositoryImpl @Inject constructor(
    private val firebaseDatabase: FirebaseDatabase,
    private val localeService: LocaleService
) : CvRepository {

    override suspend fun projects(): List<Project> {
        val response = fetchCvResponse()
        val resolver = response.resources.stringResolver(localeService.locale)

        return response.projects.map { project ->
            project.copy(
                name = resolver(project.name),
                description = resolver(project.description),
                duties = resolver(project.duties)
            )
        }
    }

    override suspend fun project(id: String): Project? = projects().firstOrNull { it.id == id }

    override suspend fun contacts(): Contacts {
        val response = fetchCvResponse()
        val resolver = response.resources.stringResolver(localeService.locale)

        return response.contacts?.let { contacts ->
            contacts.copy(
                cvUrl = resolver(contacts.cvUrl),
                name = resolver(contacts.name),
                profession = resolver(contacts.profession)
            )
        } ?: Contacts()
    }

    override suspend fun commons(): List<CommonSection> {
        val response = fetchCvResponse()
        val resolver = response.resources.stringResolver(localeService.locale)

        return response.common?.sections?.map { section ->
            section.copy(
                title = resolver(section.title),
                description = resolver(section.description)
            )
        }.orEmpty()
    }

    private suspend fun fetchCvResponse(): CvResponse =
        firebaseDatabase.reference.get().await().getValue(CvResponse::class.java)
            ?: throw IllegalStateException("Missing Firebase data")

    private fun Map<String, Map<String, String>>.stringResolver(
        locale: String
    ): (String?) -> String? {
        val localized = this[locale]
        val fallback = this[LocaleService.LOCALE_EN]
        return { key ->
            if (key == null) {
                null
            } else {
                localized?.get(key) ?: fallback?.get(key) ?: key
            }
        }
    }
}
