package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger

/**
 * Создаёт Router Activity. Навигация, закрытие и лог появляются только в `onCreate`, поэтому Router нельзя создать
 * вместе с ViewModel.
 *
 * @param ROUTER Router Activity
 */
// Без out: с ним Dagger искал бы ActivityRouterFactory<? extends ROUTER>, а создан ActivityRouterFactory<ROUTER>.
@StrataDaggerGeneratedApi
public fun interface ActivityRouterFactory<ROUTER> {

    /**
     * Создаёт новый Router.
     *
     * @param holder навигация Activity: команды идут в корневой стек
     * @param closer закрывает эту Activity
     * @param logger лог Activity
     * @return новый Router
     */
    public fun create(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER
}
