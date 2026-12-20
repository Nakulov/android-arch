package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving.WizardSaver
import io.github.nakulov.strata.sample.wizard.shell.router.WizardNavigation

// Общая фича шагов мастера: живёт во ViewModel оболочки, шаги видят её как FeatureHandle. Порядок шагов знает она;
// переход и завершение — News в Router оболочки.
internal class WizardFeature(
    steps: List<Route>,
) : Feature<WizardAction, WizardState, WizardAction, WizardNavigation>(
    initialState = WizardState(steps = steps, marks = 0),
    actor = WizardActor(),
    reducer = { state, effect ->
        when (effect) {
            is WizardAction.Mark -> state.copy(marks = state.marks + 1)
            is WizardAction.Open -> state
            is WizardAction.Finish -> state
            is WizardAction.Next -> state
        }
    },
    postProcessor = { state, effect ->
        when (effect) {
            is WizardAction.Open -> listOf(Reaction.Out(news = WizardNavigation.OpenStep(step = effect.step)))
            is WizardAction.Finish -> listOf(Reaction.Out(news = WizardNavigation.Finished(marks = state.marks)))
            is WizardAction.Next -> listOf(Reaction.Out(news = createNextNavigation(state, effect.from)))
            is WizardAction.Mark -> emptyList()
        }
    },
    saver = WizardSaver(),
)

private fun createNextNavigation(state: WizardState, from: Route): WizardNavigation {
    val index = state.steps
        .indexOf(from)
    check(index >= 0) { "Шага нет в мастере: $from" }
    val next = state.steps
        .getOrNull(index + 1)
    return if (next == null) {
        WizardNavigation.Finished(marks = state.marks)
    } else {
        WizardNavigation.OpenStep(step = next)
    }
}
