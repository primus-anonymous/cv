package com.neocaptainnemo.cv.core.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.mockk.mockk
import io.mockk.verify

class AnalyticsServiceImplTest :
    ShouldSpec({

        should("forward every analytics event value to FirebaseAnalytics") {
            val firebaseAnalytics: FirebaseAnalytics = mockk(relaxed = true)
            val service = AnalyticsServiceImpl(firebaseAnalytics)

            AnalyticsEvent.entries.forEach { event ->
                service.log(event)
                verify { firebaseAnalytics.logEvent(event.eventValue, null) }
            }
        }

        should("have unique event values for all analytics events") {
            val uniqueValues = AnalyticsEvent.entries.map { it.eventValue }.toSet()
            uniqueValues shouldHaveSize AnalyticsEvent.entries.size
        }
    })
