package io.github.nakulov.strata.navigation.log

import android.util.Log

private const val LOG_TAG = "Strata"

// Обёртка над android.util.Log: системный вызов — только здесь.
internal class AndroidLogger : StrataNavigationLogger {

    override fun warn(message: String) {
        Log.w(LOG_TAG, message)
    }
}
