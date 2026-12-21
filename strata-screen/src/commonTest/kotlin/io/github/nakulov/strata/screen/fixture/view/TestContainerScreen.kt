package io.github.nakulov.strata.screen.fixture.view

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataContainerView

class TestContainerScreen(
    private val events: ScreenTestEvents,
    private val initialCount: Int,
) : StrataContainerScreen<TestViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter, TestViewModel>(
    viewModelClass = TestViewModel::class,
) {

    override val view: StrataContainerView<TestViewState, ScreenTestNews.Shown, ScreenTestActions> =
        TestContainerView(events)

    override fun createViewModel(): TestViewModel {
        return TestViewModel(
            feature = ScreenTestFeature(initialCount, saver = ScreenTestSaver()),
            screenEvents = events,
        )
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): TestRouter {
        return TestRouter(navigator, logger)
    }
}
