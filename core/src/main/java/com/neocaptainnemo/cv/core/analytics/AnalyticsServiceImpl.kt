package com.neocaptainnemo.cv.core.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject

internal class AnalyticsServiceImpl @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics
) : AnalyticsService {

    override fun log(event: AnalyticsEvent) {
        firebaseAnalytics.logEvent(event.eventValue, null)
    }
}
