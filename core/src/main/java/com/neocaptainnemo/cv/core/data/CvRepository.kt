package com.neocaptainnemo.cv.core.data

import com.neocaptainnemo.cv.core.model.CommonSection
import com.neocaptainnemo.cv.core.model.Contacts
import com.neocaptainnemo.cv.core.model.Project
import kotlinx.coroutines.flow.Flow

interface CvRepository {

    /**
     * Provides the list of projects.
     */
    fun projects(): Flow<List<Project>>

    /**
     * Provides a single project matching [id], or null if not found.
     */
    fun project(id: String): Flow<Project?>

    /**
     * Provides contact information.
     */
    fun contacts(): Flow<Contacts>

    /**
     * Provides common CV information sections.
     */
    fun commons(): Flow<List<CommonSection>>
}
