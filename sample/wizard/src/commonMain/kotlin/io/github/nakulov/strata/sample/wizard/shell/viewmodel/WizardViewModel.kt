package io.github.nakulov.strata.sample.wizard.shell.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.WizardFeature
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRouter
import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

// ViewModel оболочки мастера в хранилище записи-контейнера: держит общую фичу, шаги берут её как FeatureHandle.
internal class WizardViewModel(
    private val feature: WizardFeature,
) : StrataViewModel<WizardViewState, NoEvents, NoActions, WizardRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<WizardViewState> = viewStateOf(feature) { state ->
        WizardViewState(marks = state.marks)
    }

    // Своих действий у оболочки нет: шаги работают с фичей через handle.
    override val actions: NoActions = NoActions

    val handle: FeatureHandle<WizardAction, WizardState>
        get() = feature
}
