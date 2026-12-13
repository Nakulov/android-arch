package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import kotlinx.coroutines.flow.StateFlow

class TestViewModel(
    feature: ScreenTestFeature,
    private val events: ScreenTestEvents,
) : StrataViewModel<Int>(features = listOf(feature)) {

    override val viewState: StateFlow<Int> = feature.state

    override fun onCreate() {
        events.onCreate(count = viewState.value)
    }

    override fun onVisible(reason: VisibilityReason) {
        events.onVisible(reason)
    }

    override fun onHidden(reason: VisibilityReason) {
        events.onHidden(reason)
    }
}
