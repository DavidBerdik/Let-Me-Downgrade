package com.berdik.letmedowngrade.utils

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * Compose-readable and LiveData-readable tri-state module readiness for the settings UI.
 *
 * Starts at [ModuleReadiness.Unknown] while [io.github.libxposed.service.XposedService] binding
 * is in progress. [PrefManager.loadPrefs] calls [markReady] after remote preferences bind
 * successfully, or [markNotActiveIfUnknown] when bind times out.
 */
class XposedChecker {
    companion object {
        private val mainHandler = Handler(Looper.getMainLooper())
        private val readinessState = mutableStateOf(ModuleReadiness.Unknown)
        private val readinessLiveData = MutableLiveData(ModuleReadiness.Unknown)

        fun markReady() {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applyReady()
            } else {
                mainHandler.post { applyReady() }
            }
        }

        fun markNotActiveIfUnknown() {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applyNotActiveIfUnknown()
            } else {
                mainHandler.post { applyNotActiveIfUnknown() }
            }
        }

        fun getReadiness(): ModuleReadiness {
            return readinessState.value
        }

        fun isEnabled(): Boolean {
            return readinessState.value == ModuleReadiness.Ready
        }

        fun getReadinessAsLiveData(): LiveData<ModuleReadiness> {
            return readinessLiveData
        }

        private fun applyReady() {
            readinessState.value = ModuleReadiness.Ready
            readinessLiveData.value = ModuleReadiness.Ready
        }

        private fun applyNotActiveIfUnknown() {
            if (readinessState.value != ModuleReadiness.Unknown) {
                return
            }
            readinessState.value = ModuleReadiness.NotActive
            readinessLiveData.value = ModuleReadiness.NotActive
        }
    }
}