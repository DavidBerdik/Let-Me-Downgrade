package com.berdik.letmedowngrade.utils

/**
 * Tri-state LSPosed module readiness for the settings UI.
 *
 * Used by [XposedChecker] and [com.berdik.letmedowngrade.MainActivity] to avoid showing
 * the disabled UI while [io.github.libxposed.service.XposedService] binding is still in progress.
 */
enum class ModuleReadiness {
    /** XposedService bind not yet confirmed; splash screen remains visible. */
    Unknown,

    /** Remote preferences bound; enabled UI is shown. */
    Ready,

    /** Bind timed out with no service; disabled guidance is shown. */
    NotActive,
}