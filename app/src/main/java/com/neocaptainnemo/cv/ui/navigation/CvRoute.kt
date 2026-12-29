package com.neocaptainnemo.cv.ui.navigation

import kotlinx.serialization.Serializable

sealed interface CvRoute {
    @Serializable
    data object Contacts : CvRoute

    @Serializable
    data object Projects : CvRoute

    @Serializable
    data object Common : CvRoute

    @Serializable
    data class ProjectDetails(val projectId: String) : CvRoute {
        companion object {
            const val ARG_PROJECT_ID = "projectId"
        }
    }
}
