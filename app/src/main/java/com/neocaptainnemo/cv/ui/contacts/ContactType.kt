package com.neocaptainnemo.cv.ui.contacts

import com.neocaptainnemo.cv.core.analytics.AnalyticsEvent

enum class ContactType(val analyticsEvent: AnalyticsEvent) {
    EMAIL(AnalyticsEvent.EMAIL_CLICKED),
    PHONE(AnalyticsEvent.PHONE_CLICKED),
    GIT_HUB(AnalyticsEvent.GIT_HUB_CLICKED),
    CV(AnalyticsEvent.CV_CLICKED),
    TELEGRAM(AnalyticsEvent.TELEGRAM_CLICKED)
}
