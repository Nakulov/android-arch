package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory

/**
 * Компонент Dagger одного стека. От него наследует компонент, который создаёт `strata-dagger-ksp`.
 *
 * ### Как работает
 * Компонент живёт вместе со стеком. Всё, что из него берут, видит одни и те же объекты с [StackScope].
 */
@StrataDaggerGeneratedApi
public interface StackComponent {

    /**
     * Создаёт экраны стека.
     *
     * @return фабрики экранов; пусто, если экранов в стеке нет
     */
    public fun getScreens(): Set<ScreenFactory<*>>
}
