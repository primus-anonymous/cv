package com.neocaptainnemo.cv.ui.contacts

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class ContactSection(
    val type: ContactType,
    @StringRes val title: Int,
    @StringRes val subTitle: Int,
    @DrawableRes val img: Int,
    val value: String
)
