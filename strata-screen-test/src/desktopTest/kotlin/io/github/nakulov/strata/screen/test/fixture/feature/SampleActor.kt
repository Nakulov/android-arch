package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Effect фикстуры — само действие: проверяется сценарий экрана, а не логика фичи.
class SampleActor : Actor<SampleAction, Int, SampleAction>() {

    init {
        on<SampleAction.Count>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<SampleAction.Emit>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
