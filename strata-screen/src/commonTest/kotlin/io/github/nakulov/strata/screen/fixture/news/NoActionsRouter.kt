package io.github.nakulov.strata.screen.fixture.news

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNavigation
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions

// Router экрана без действий: результат экрана сверху передать некуда — остаётся предупреждение по умолчанию.
class NoActionsRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ScreenTestNavigation, NoActions>(
    navigationClass = ScreenTestNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ScreenTestNavigation) {
        navigator.execute(news.command)
    }
}
