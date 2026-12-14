package io.github.nakulov.strata.core.log

import android.util.Log

private const val LOG_TAG = "Strata"

internal actual fun createPlatformLogger(): StrataCoreLogger {
    return StrataCoreLogger { message -> Log.w(LOG_TAG, message) }
}
