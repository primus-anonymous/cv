package com.neocaptainnemo.cv.core.locale

interface LocaleService {

    /**
     * Retrieves the code of the current primary device locale, mapped to a supported CV language.
     */
    val locale: String

    companion object {
        const val LOCALE_EN = "en"
        const val LOCALE_RU = "ru"
    }
}
