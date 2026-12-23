package io.github.nakulov.strata.dagger.fixture

import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions

class SearchRouter(
    logger: StrataScreenLogger,
) : Router<NoNavigation, NoActions>(
    navigationClass = NoNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: NoNavigation) {
        // У NoNavigation нет значений: вызвать функцию не с чем.
    }
}
