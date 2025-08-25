package com.pegdesk.android.`object`

import androidx.appcompat.app.AppCompatDelegate
import com.pegdesk.android.constants.PegDeskConstants

object ThemeHelper {

    fun applyTheme(theme: String) {
        when (theme) {
            PegDeskConstants.LIGHT_MODE -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            PegDeskConstants.DARK_MODE -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)

        }
    }
}