package io.github.nakulov.strata.navigation

import kotlin.concurrent.Volatile

/**
 * Настройки навигации Strata.
 */
public object StrataNavigation {

    /**
     * Куда навигация пишет предупреждения; по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`,
     * десктоп `System.err`.
     */
    @Volatile
    public var logger: StrataNavigationLogger = createPlatformLogger()
}
