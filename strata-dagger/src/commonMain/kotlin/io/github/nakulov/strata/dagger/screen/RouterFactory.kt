package io.github.nakulov.strata.dagger.screen

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger

/**
 * Создаёт Router экрана. Навигацию и лог экран получает только при показе, поэтому Router нельзя создать вместе с
 * остальными частями экрана.
 *
 * @param ROUTER Router экрана
 */
// Без out: с ним Dagger искал бы RouterFactory<? extends ROUTER>, а создан RouterFactory<ROUTER>.
@StrataDaggerGeneratedApi
public fun interface RouterFactory<ROUTER> {

    /**
     * Создаёт новый Router.
     *
     * @param navigator навигация этого экрана
     * @param logger лог экрана
     * @return новый Router
     */
    public fun create(navigator: Navigator, logger: StrataScreenLogger): ROUTER
}
