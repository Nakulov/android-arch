package io.github.nakulov.strata.sample.dagger.catalog.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.CatalogFeature
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.view.model.CatalogViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class CatalogViewModel
@Inject constructor(
    private val feature: CatalogFeature,
) : StrataViewModel<CatalogViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<CatalogViewState> = viewStateOf(feature) { state ->
        CatalogViewState(products = state.products)
    }

    override val actions: NoActions = NoActions

    override fun onCreate() {
        feature.accept(CatalogAction.Load)
    }
}
