package io.github.nakulov.strata.core.fixture

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.StrataTestApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(StrataTestApi::class)
class RecordingFeatureHandle : FeatureHandle<TestAction, Int>() {

    override val state: StateFlow<Int> = MutableStateFlow(value = INITIAL_STATE)
    val actions = mutableListOf<TestAction>()

    override fun receive(action: TestAction) {
        actions += action
    }
}
