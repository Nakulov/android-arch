package io.github.nakulov.strata.screen.log

internal actual fun createPlatformLogger(): StrataScreenLogger {
    return AndroidLogger()
}
