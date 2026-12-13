package io.github.nakulov.strata.navigation

import java.io.PrintStream

internal actual fun createPlatformLogger(): StrataNavigationLogger {
    return createStreamLogger(System.err)
}

internal fun createStreamLogger(stream: PrintStream): StrataNavigationLogger {
    return StrataNavigationLogger { message -> stream.println(message) }
}
