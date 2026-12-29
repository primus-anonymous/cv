package com.neocaptainnemo.cv.core.locale

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.Locale

class LocaleServiceImplTest :
    ShouldSpec({

        val configuration: Configuration = mockk()
        val resources: Resources = mockk()
        val context: Context = mockk()
        lateinit var service: LocaleServiceImpl

        beforeTest {
            mockkStatic(ConfigurationCompat::class)
            every { context.resources } returns resources
            every { resources.configuration } returns configuration
            service = LocaleServiceImpl(context)
        }

        afterTest {
            unmockkStatic(ConfigurationCompat::class)
            clearAllMocks()
        }

        should("return ru when primary device locale is Russian") {
            val localeList = mockk<LocaleListCompat> {
                every { get(0) } returns Locale.forLanguageTag("ru-RU")
            }
            every { ConfigurationCompat.getLocales(configuration) } returns localeList

            service.locale shouldBe LocaleService.LOCALE_RU
        }

        should("return en when primary device locale is English") {
            val localeList = mockk<LocaleListCompat> {
                every { get(0) } returns Locale.US
            }
            every { ConfigurationCompat.getLocales(configuration) } returns localeList

            service.locale shouldBe LocaleService.LOCALE_EN
        }

        should("fall back to en for unsupported device locales") {
            val localeList = mockk<LocaleListCompat> {
                every { get(0) } returns Locale.GERMAN
            }
            every { ConfigurationCompat.getLocales(configuration) } returns localeList

            service.locale shouldBe LocaleService.LOCALE_EN
        }

        should("fall back to en when device locale list is empty") {
            val localeList = mockk<LocaleListCompat> {
                every { get(0) } returns null
            }
            every { ConfigurationCompat.getLocales(configuration) } returns localeList

            service.locale shouldBe LocaleService.LOCALE_EN
        }
    })
