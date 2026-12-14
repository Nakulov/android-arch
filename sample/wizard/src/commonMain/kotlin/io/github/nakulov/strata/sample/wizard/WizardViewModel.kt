package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

// ViewModel оболочки мастера в хранилище записи-контейнера: держит общую фичу, шаги берут её как FeatureHandle.
internal class WizardViewModel(
    private val feature: WizardFeature,
) : StrataViewModel<WizardState, Nothing, Unit, WizardRouter>(
    features = listOf(feature),
    eventClass = Nothing::class,
) {

    override val viewState: StateFlow<WizardState> = viewStateOf(feature) { state -> state }

    // Своих действий у оболочки нет: шаги работают с фичей через handle.
    override val actions: Unit
        get() = Unit

    val handle: FeatureHandle<WizardAction, WizardState>
        get() = feature
}
