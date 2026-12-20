package io.github.nakulov.strata.sample.payment.confirm.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.ConfirmFeature
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.payment.confirm.view.ConfirmActions
import io.github.nakulov.strata.sample.payment.confirm.view.model.ConfirmViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ConfirmViewModel(
    private val feature: ConfirmFeature,
) : StrataViewModel<ConfirmViewState, NoEvents, ConfirmActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ConfirmActions {

    override val viewState: StateFlow<ConfirmViewState> = viewStateOf(feature) { state ->
        ConfirmViewState(isHintShown = state.isHintShown)
    }

    override val actions: ConfirmActions
        get() = this

    override fun toggleHint() {
        feature.accept(ConfirmAction.ToggleHint)
    }
}
