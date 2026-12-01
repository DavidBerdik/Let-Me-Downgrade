package com.berdik.letmedowngrade.utils

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

enum class XposedModuleState {
    Unknown,
    Enabled,
    Disabled,
}

class XposedChecker {
    companion object {
        private const val DISABLE_TIMEOUT_MS = 1_000L

        private val mainHandler = Handler(Looper.getMainLooper())
        private val moduleState = mutableStateOf(XposedModuleState.Unknown)
        private val moduleStateLiveData = MutableLiveData(XposedModuleState.Unknown)

        @Volatile
        private var disableTimeoutPosted = false
        private var disableTimeoutRunnable: Runnable? = null

        fun getStateLiveData(): LiveData<XposedModuleState> = moduleStateLiveData

        fun getState(): XposedModuleState = moduleState.value

        fun scheduleDisableTimeoutIfNeeded() {
            if (disableTimeoutPosted) {
                return
            }
            disableTimeoutPosted = true
            val runnable = Runnable { flagAsDisabled() }
            disableTimeoutRunnable = runnable
            mainHandler.postDelayed(runnable, DISABLE_TIMEOUT_MS)
        }

        fun flagAsEnabled() {
            cancelDisableTimeout()
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applyState(XposedModuleState.Enabled)
            } else {
                mainHandler.post { applyState(XposedModuleState.Enabled) }
            }
        }

        fun flagAsDisabled() {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applyDisabledIfStillUnknown()
            } else {
                mainHandler.post { applyDisabledIfStillUnknown() }
            }
        }

        fun isEnabled(): Boolean {
            return moduleState.value == XposedModuleState.Enabled
        }

        private fun applyDisabledIfStillUnknown() {
            if (moduleState.value == XposedModuleState.Unknown) {
                applyState(XposedModuleState.Disabled)
            }
        }

        private fun applyState(state: XposedModuleState) {
            moduleState.value = state
            moduleStateLiveData.value = state
        }

        private fun cancelDisableTimeout() {
            disableTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            disableTimeoutRunnable = null
        }
    }
}