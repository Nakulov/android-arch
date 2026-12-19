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
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.view.StrataView

class TestScreen(
    private val events: ScreenTestEvents,
    private val initialCount: Int,
    private val newsOnHidden: ScreenNews?,
) : StrataScreen<TestViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter, TestViewModel>(
    viewModelClass = TestViewModel::class,
) {

    override val view: StrataView<TestViewState, ScreenTestNews.Shown, ScreenTestActions> = TestView(events)

    override fun createViewModel(): TestViewModel {
        return TestViewModel(
            feature = ScreenTestFeature(initialCount = initialCount, saver = ScreenTestSaver()),
            screenEvents = events,
            newsOnHidden = newsOnHidden,
        )
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): TestRouter {
        return TestRouter(navigator, logger)
    }
}
