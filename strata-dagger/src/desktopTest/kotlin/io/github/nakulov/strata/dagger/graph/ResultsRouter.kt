package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import javax.inject.Inject

class ResultsRouter
@Inject constructor(
    session: ResultsSession,
    logger: StrataScreenLogger,
) : Router<NoNavigation, NoActions>(
    navigationClass = NoNavigation::class,
    logger = logger,
) {

    init {
        session.addPart(ROUTER_PART)
    }

    override fun onNavigation(news: NoNavigation) {
        // У NoNavigation нет значений: вызвать функцию не с чем.
    }
}
