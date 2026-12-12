package io.github.nakulov.strata.core

import kotlin.concurrent.Volatile

/**
 * Настройки ядра Strata.
 */
public object StrataCore {

    /**
     * Куда ядро пишет предупреждения; по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`,
     * десктоп `System.err`.
     */
    @Volatile
    public var logger: StrataCoreLogger = createPlatformLogger()
}
