package io.github.nakulov.strata.sample.wizard.step.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.step.view.StepActions
import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

// Своей фичи у шага нет: данные и переходы — у общей фичи мастера, шаг знает только свой маршрут и заголовок.
internal class StepViewModel(
    private val route: Route,
    title: String,
    private val wizard: FeatureHandle<WizardAction, WizardState>,
) : StrataViewModel<StepViewState, NoEvents, StepActions, NoNavigationRouter>(
    features = emptyList(),
    sharedFeatures = listOf(wizard),
    eventClass = NoEvents::class,
),
    StepActions {

    override val viewState: StateFlow<StepViewState> = viewStateOf(wizard) { state ->
        StepViewState(
            title = title,
            marks = state.marks,
            isLast = state.steps
                .last() == route,
        )
    }

    override val actions: StepActions
        get() = this

    override fun mark() {
        wizard.accept(WizardAction.Mark)
    }

    override fun goNext() {
        wizard.accept(WizardAction.Next(from = route))
    }
}
