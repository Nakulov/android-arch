package io.github.nakulov.strata.navigation.log

// Обёртка над System.err: системный вызов — только здесь.
internal class StderrLogger : StrataNavigationLogger {

    override fun warn(message: String) {
        System.err.println(message)
    }
}
