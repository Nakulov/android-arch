package io.github.nakulov.strata.sample.windows.dialog.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.DialogFeature
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRouter
import io.github.nakulov.strata.sample.windows.dialog.view.DialogActions
import io.github.nakulov.strata.sample.windows.dialog.view.model.DialogViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class DialogViewModel(
    private val feature: DialogFeature,
) : StrataViewModel<DialogViewState, NoEvents, DialogActions, DialogRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    DialogActions {

    override val viewState: StateFlow<DialogViewState> = viewStateOf(feature) { state ->
        DialogViewState(text = state.text)
    }

    override val actions: DialogActions
        get() = this

    override fun close() {
        feature.accept(DialogAction.Close)
    }
}
