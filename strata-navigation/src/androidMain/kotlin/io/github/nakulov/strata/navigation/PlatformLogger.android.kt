package io.github.nakulov.strata.navigation

import android.util.Log

private const val LOG_TAG = "Strata"

internal actual fun createPlatformLogger(): StrataNavigationLogger {
    return StrataNavigationLogger { message -> Log.w(LOG_TAG, message) }
}
