package io.github.nakulov.strata.screen.log

// Обёртка над System.err: системный вызов — только здесь.
internal class StderrLogger : StrataScreenLogger {

    override fun warn(message: String) {
        System.err.println(message)
    }
}
