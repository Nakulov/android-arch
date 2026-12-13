package io.github.nakulov.strata.screen.fixture.news

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNavigation
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Результат ScreenTestResult переводится в действие экрана — по нему тест видит, что Router получил actions
// ViewModel; остальные результаты — предупреждение по умолчанию.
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

    override fun onResult(result: NavigationResult, actions: ScreenTestActions) {
        if (result is ScreenTestResult) {
            actions.emit(ScreenTestNews.Shown(count = result.count))
        } else {
            super.onResult(result, actions)
        }
    }
}
