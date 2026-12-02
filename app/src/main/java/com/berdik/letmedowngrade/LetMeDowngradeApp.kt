package com.berdik.letmedowngrade

import android.app.Application
import com.berdik.letmedowngrade.utils.PrefManager

/**
 * Application entry point for early LSPosed service binding.
 *
 * Calls [com.berdik.letmedowngrade.utils.PrefManager.loadPrefs] before
 * [MainActivity] starts so XposedService can bind during the splash screen phase.
 */
class LetMeDowngradeApp : Application() {

    override fun onCreate() {
        super.onCreate()
        PrefManager.loadPrefs()
    }
}