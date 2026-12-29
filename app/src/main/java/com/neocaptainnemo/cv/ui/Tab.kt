package com.neocaptainnemo.cv.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.neocaptainnemo.cv.R
import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent
import com.neocaptainnemo.cv.ui.navigation.CvRoute

enum class Tab(
    val route: CvRoute,
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
    val analyticsEvent: AnalyticsEvent
) {
    CONTACTS(
        route = CvRoute.Contacts,
        title = R.string.title_contacts,
        icon = R.drawable.ic_call,
        analyticsEvent = AnalyticsEvent.CONTACTS_CLICKED
    ),
    PROJECTS(
        route = CvRoute.Projects,
        title = R.string.projects,
        icon = R.drawable.ic_store,
        analyticsEvent = AnalyticsEvent.PROJECTS_CLICKED
    ),
    COMMON(
        route = CvRoute.Common,
        title = R.string.action_common,
        icon = R.drawable.ic_common,
        analyticsEvent = AnalyticsEvent.COMMON_CLICKED
    )
}
