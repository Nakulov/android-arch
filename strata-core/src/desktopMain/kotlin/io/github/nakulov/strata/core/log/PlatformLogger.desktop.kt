package io.github.nakulov.strata.core.log

import java.io.PrintStream

internal actual fun createPlatformLogger(): StrataCoreLogger {
    return createStreamLogger(System.err)
}

internal fun createStreamLogger(stream: PrintStream): StrataCoreLogger {
    return StrataCoreLogger { message -> stream.println(message) }
}
