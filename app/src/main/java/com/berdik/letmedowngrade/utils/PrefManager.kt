package com.berdik.letmedowngrade.utils

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.MutableLiveData
import com.berdik.letmedowngrade.BuildConfig
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper
import androidx.core.content.edit

object PrefManager {
    private const val HOOK_ACTIVE_KEY = "hookActive"
    private const val SIGNATURE_BYPASS_ACTIVE_KEY = "signatureBypassActive"
    private const val BIND_TIMEOUT_MS = 1500L

    private var prefs: SharedPreferences? = null
    private val hookActiveLiveData = MutableLiveData<Boolean>()
    private val signatureBypassActiveLiveData = MutableLiveData<Boolean>()
    private var serviceListenerRegistered = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var bindTimeoutRunnable: Runnable? = null

    fun loadPrefs() {
        if (!serviceListenerRegistered) {
            serviceListenerRegistered = true
            scheduleBindTimeout()
            XposedServiceHelper.registerListener(object : XposedServiceHelper.OnServiceListener {
                override fun onServiceBind(service: XposedService) {
                    prefs = service.getRemotePreferences(BuildConfig.APPLICATION_ID)
                    val hookActive = prefs!!.getBoolean(HOOK_ACTIVE_KEY, false)
                    val signatureBypassActive = prefs!!.getBoolean(SIGNATURE_BYPASS_ACTIVE_KEY, false)
                    mainHandler.post {
                        cancelBindTimeout()
                        hookActiveLiveData.value = hookActive
                        signatureBypassActiveLiveData.value = signatureBypassActive
                        XposedChecker.markReady()
                    }
                }

                override fun onServiceDied(service: XposedService) {}
            })
        }
    }

    private fun scheduleBindTimeout() {
        cancelBindTimeout()
        val runnable = Runnable {
            bindTimeoutRunnable = null
            XposedChecker.markNotActiveIfUnknown()
        }
        bindTimeoutRunnable = runnable
        mainHandler.postDelayed(runnable, BIND_TIMEOUT_MS)
    }

    private fun cancelBindTimeout() {
        bindTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        bindTimeoutRunnable = null
    }

    fun isHookOn(): Boolean {
        if (!XposedChecker.isEnabled()) {
            return false
        }
        hookActiveLiveData.value?.let { return it }
        return prefs?.getBoolean(HOOK_ACTIVE_KEY, false) ?: false
    }

    fun toggleHookState() {
        if (XposedChecker.isEnabled()) {
            setHookState(!isHookOn())
        }
    }

    fun isSignatureBypassOn(): Boolean {
        if (!XposedChecker.isEnabled()) {
            return false
        }
        signatureBypassActiveLiveData.value?.let { return it }
        return prefs?.getBoolean(SIGNATURE_BYPASS_ACTIVE_KEY, false) ?: false
    }

    fun toggleSignatureBypassState() {
        if (XposedChecker.isEnabled()) {
            setSignatureBypassState(!isSignatureBypassOn())
        }
    }

    @SuppressLint("ApplySharedPref")
    private fun setHookState(prefVal: Boolean) {
        if (XposedChecker.isEnabled() && prefs != null) {
            hookActiveLiveData.value = prefVal
            prefs!!.edit(commit = true) { putBoolean(HOOK_ACTIVE_KEY, prefVal) }
        }
    }

    @SuppressLint("ApplySharedPref")
    private fun setSignatureBypassState(prefVal: Boolean) {
        if (XposedChecker.isEnabled() && prefs != null) {
            signatureBypassActiveLiveData.value = prefVal
            prefs!!.edit(commit = true) { putBoolean(SIGNATURE_BYPASS_ACTIVE_KEY, prefVal) }
        }
    }

    fun getHookActiveAsLiveData(): MutableLiveData<Boolean> {
        return hookActiveLiveData
    }

    fun getSignatureBypassActiveAsLiveData(): MutableLiveData<Boolean> {
        return signatureBypassActiveLiveData
    }
}