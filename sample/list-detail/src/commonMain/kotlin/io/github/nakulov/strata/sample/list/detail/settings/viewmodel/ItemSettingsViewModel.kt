package io.github.nakulov.strata.sample.list.detail.settings.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.ItemSettingsFeature
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRouter
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsActions
import io.github.nakulov.strata.sample.list.detail.settings.view.model.ItemSettingsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemSettingsViewModel(
    private val feature: ItemSettingsFeature,
) : StrataViewModel<ItemSettingsViewState, NoEvents, ItemSettingsActions, ItemSettingsRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemSettingsActions {

    override val viewState: StateFlow<ItemSettingsViewState> = viewStateOf(feature) { state ->
        ItemSettingsViewState(title = state.title)
    }

    override val actions: ItemSettingsActions
        get() = this

    override fun close() {
        feature.accept(ItemSettingsAction.Close)
    }
}
