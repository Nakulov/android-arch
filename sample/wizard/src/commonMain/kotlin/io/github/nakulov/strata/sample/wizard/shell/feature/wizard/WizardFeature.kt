package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving.WizardSaver
import io.github.nakulov.strata.sample.wizard.shell.router.WizardNavigation

// Общая фича шагов мастера: живёт во ViewModel оболочки, шаги видят её как FeatureHandle; переход и завершение —
// News в Router оболочки.
internal class WizardFeature :
    Feature<WizardAction, WizardState, WizardAction, WizardNavigation>(
        initialState = WizardState(marks = 0),
        actor = WizardActor(),
        reducer = { state, effect ->
            when (effect) {
                is WizardAction.Mark -> state.copy(marks = state.marks + 1)
                is WizardAction.Open -> state
                is WizardAction.Finish -> state
            }
        },
        postProcessor = { state, effect ->
            when (effect) {
                is WizardAction.Open -> listOf(Reaction.Out(news = WizardNavigation.OpenStep(step = effect.step)))
                is WizardAction.Finish -> listOf(Reaction.Out(news = WizardNavigation.Finished(marks = state.marks)))
                is WizardAction.Mark -> emptyList()
            }
        },
        saver = WizardSaver(),
    )
