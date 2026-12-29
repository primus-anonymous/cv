package com.neocaptainnemo.cv.core.locale

import android.content.Context
import androidx.core.os.ConfigurationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class LocaleServiceImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocaleService {

    override val locale: String
        get() {
            val currentLocale = ConfigurationCompat.getLocales(context.resources.configuration)[0]
            return if (currentLocale?.language == LocaleService.LOCALE_RU) {
                LocaleService.LOCALE_RU
            } else {
                LocaleService.LOCALE_EN
            }
        }
}
