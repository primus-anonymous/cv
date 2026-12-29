package com.neocaptainnemo.cv.core.data

import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.core.model.Contacts
import com.neocaptainnemo.cv.core.model.Project

interface CvRepository {

    /**
     * Fetches the list of projects.
     */
    suspend fun projects(): List<Project>

    /**
     * Fetches a single project matching [id], or null if not found.
     */
    suspend fun project(id: String): Project?

    /**
     * Fetches contact information.
     */
    suspend fun contacts(): Contacts

    /**
     * Fetches common CV information sections.
     */
    suspend fun commons(): List<CommonSection>
}
