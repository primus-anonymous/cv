package com.neocaptainnemo.cv.core.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.neocaptainnemo.cv.core.locale.LocaleService
import com.neocaptainnemo.cv.core.model.CommonResponse
import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.core.model.Contacts
import com.neocaptainnemo.cv.core.model.ContactsResponse
import com.neocaptainnemo.cv.core.model.Project
import com.neocaptainnemo.cv.core.model.ProjectsResponse
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

internal class CvRepositoryImpl @Inject constructor(
    private val firebaseDatabase: FirebaseDatabase,
    private val localeService: LocaleService
) : CvRepository {

    override fun projects(): Flow<List<Project>> =
        observeValue<ProjectsResponse>().map { response ->
            val resolver = response.resources.stringResolver(localeService.locale)

            response.projects.map { project ->
                project.copy(
                    name = resolver(project.name),
                    description = resolver(project.description),
                    duties = resolver(project.duties)
                )
            }
        }

    override fun project(id: String): Flow<Project?> = projects()
        .map { list -> list.firstOrNull { it.id == id } }

    override fun contacts(): Flow<Contacts> = observeValue<ContactsResponse>().map { response ->
        val resolver = response.resources.stringResolver(localeService.locale)

        response.contacts?.let { contacts ->
            contacts.copy(
                cvUrl = resolver(contacts.cvUrl),
                name = resolver(contacts.name),
                profession = resolver(contacts.profession)
            )
        } ?: Contacts()
    }

    override fun commons(): Flow<List<CommonSection>> =
        observeValue<CommonResponse>().map { response ->
            val resolver = response.resources.stringResolver(localeService.locale)

            response.common?.sections?.map { section ->
                section.copy(
                    title = resolver(section.title),
                    description = resolver(section.description)
                )
            }.orEmpty()
        }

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

    private inline fun <reified T> observeValue(): Flow<T> = callbackFlow {
        val reference = firebaseDatabase.reference
        val valueListener = object : ValueEventListener {
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }

            override fun onDataChange(snapshot: DataSnapshot) {
                val value = snapshot.getValue(T::class.java)
                if (value != null) {
                    trySend(value)
                } else {
                    close(IllegalStateException("Missing Firebase data for ${T::class.simpleName}"))
                }
            }
        }

        reference.addValueEventListener(valueListener)

        awaitClose {
            reference.removeEventListener(valueListener)
        }
    }
}
