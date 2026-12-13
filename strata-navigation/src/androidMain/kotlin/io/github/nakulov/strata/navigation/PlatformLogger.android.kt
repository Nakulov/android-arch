package io.github.nakulov.strata.navigation

internal actual fun createPlatformLogger(): StrataNavigationLogger {
    return AndroidLogger()
}
