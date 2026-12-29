package com.neocaptainnemo.cv.core.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import io.kotest.core.spec.style.ShouldSpec
import io.mockk.mockk
import io.mockk.verify

class AnalyticsServiceImplTest :
    ShouldSpec({

        should("forward event value to FirebaseAnalytics") {
            val firebaseAnalytics: FirebaseAnalytics = mockk(relaxed = true)
            val service = AnalyticsServiceImpl(firebaseAnalytics)

            service.log(AnalyticsEvent.CONTACTS_CLICKED)

            verify {
                firebaseAnalytics.logEvent(AnalyticsEvent.CONTACTS_CLICKED.eventValue, null)
            }
        }
    })
