package io.github.nakulov.strata.core.log

internal actual fun createPlatformLogger(): StrataCoreLogger {
    return AndroidLogger()
}
