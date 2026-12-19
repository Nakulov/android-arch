package io.github.nakulov.strata.sample.sheet.home.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.sheet.home.feature.home.SheetHomeFeature
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRouter
import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
import io.github.nakulov.strata.sample.sheet.home.view.model.SheetHomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class SheetHomeViewModel(
    private val feature: SheetHomeFeature,
) : StrataViewModel<SheetHomeViewState, NoEvents, SheetHomeActions, SheetHomeRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    SheetHomeActions {

    override val viewState: StateFlow<SheetHomeViewState> = viewStateOf(feature) { state ->
        SheetHomeViewState(count = state.count)
    }

    override val actions: SheetHomeActions
        get() = this

    override fun openSheet() {
        feature.accept(SheetHomeAction.OpenSheet)
    }

    override fun showResult(count: Int) {
        feature.accept(SheetHomeAction.ShowResult(count = count))
    }
}
