package io.github.nakulov.strata.core.log

import android.util.Log

private const val LOG_TAG = "Strata"

// Обёртка над android.util.Log: системный вызов — только здесь.
internal class AndroidLogger : StrataCoreLogger {

    override fun warn(message: String) {
        Log.w(LOG_TAG, message)
    }
}
