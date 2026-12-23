package io.github.nakulov.strata.dagger.stack

import dagger.Module
import dagger.multibindings.Multibinds
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory

/**
 * Модуль Dagger с пустым набором экранов. С ним приложение, в котором ещё нет экранов, собирается без ошибки.
 */
@StrataDaggerGeneratedApi
@Module
public interface NoScreensModule {

    /**
     * Объявляет набор экранов стека. Экраны добавляют в него их модули.
     *
     * @return набор экранов; пустой, если экранов нет
     */
    @Multibinds
    public fun screens(): Set<ScreenFactory<*>>
}
