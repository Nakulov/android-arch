package io.github.nakulov.strata.screen.fixture.view

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.viewmodel.NoNavigationActions
import io.github.nakulov.strata.screen.fixture.viewmodel.NoNavigationViewModel
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StrataView

class NoNavigationScreen(
    private val feature: ScreenTestFeature,
    nextCount: Int,
) : StrataScreen<TestViewState, NoEvents, NoNavigationActions, NoNavigationRouter, NoNavigationViewModel>(
    viewModelClass = NoNavigationViewModel::class,
) {

    override val view: StrataView<TestViewState, NoEvents, NoNavigationActions> = NoNavigationView(nextCount)

    override fun createViewModel(): NoNavigationViewModel {
        return NoNavigationViewModel(feature)
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
        return NoNavigationRouter(logger)
    }
}
