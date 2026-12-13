package io.github.nakulov.strata.screen.fixture.news

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNavigation
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// onResult не переопределён: предупреждение по умолчанию показывает, что результат дошёл до Router.
class TestRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ScreenTestNavigation, ScreenTestActions>(
    navigationClass = ScreenTestNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ScreenTestNavigation) {
        navigator.execute(news.command)
    }
}
