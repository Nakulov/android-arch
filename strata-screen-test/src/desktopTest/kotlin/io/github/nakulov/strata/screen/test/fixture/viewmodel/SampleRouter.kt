package io.github.nakulov.strata.screen.test.fixture.viewmodel

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.test.fixture.feature.SampleNavigation

class SampleRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<SampleNavigation, SampleViewModel>(
    navigationClass = SampleNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: SampleNavigation) {
        navigator.execute(news.command)
    }
}
