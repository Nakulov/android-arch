package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class WizardActor : Actor<WizardAction, WizardState, WizardAction>() {

    init {
        on<WizardAction.Mark>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<WizardAction.Open>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<WizardAction.Finish>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
