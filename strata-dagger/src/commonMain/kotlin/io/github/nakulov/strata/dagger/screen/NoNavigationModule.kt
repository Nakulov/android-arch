package io.github.nakulov.strata.dagger.screen

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.screen.news.NoNavigationRouter

/**
 * Модуль Dagger для экрана, который никуда не переходит. Он даёт фабрику готового [NoNavigationRouter]. Своего
 * компонента Router такому экрану не нужно.
 */
@StrataDaggerGeneratedApi
@Module
public object NoNavigationModule {

    /**
     * Создаёт фабрику [NoNavigationRouter]. Навигация ему не нужна, берётся только лог экрана.
     *
     * @return фабрика Router
     */
    @Provides
    public fun provideRouters(): RouterFactory<NoNavigationRouter> {
        return RouterFactory { _, logger -> NoNavigationRouter(logger) }
    }
}
