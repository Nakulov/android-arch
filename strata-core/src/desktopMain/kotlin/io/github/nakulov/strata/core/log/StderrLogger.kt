package io.github.nakulov.strata.core.log

// Обёртка над System.err: системный вызов — только здесь.
internal class StderrLogger : StrataCoreLogger {

    override fun warn(message: String) {
        System.err.println(message)
    }
}
