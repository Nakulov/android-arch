package io.github.nakulov.strata.navigation.log

internal actual fun createPlatformLogger(): StrataNavigationLogger {
    return AndroidLogger()
}
