package io.github.nakulov.strata.sample.list.detail.settings

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.ItemSettingsFeature
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRouter
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsActions
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsView
import io.github.nakulov.strata.sample.list.detail.settings.view.model.ItemSettingsViewState
import io.github.nakulov.strata.sample.list.detail.settings.viewmodel.ItemSettingsViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemSettingsScreen :
    StrataScreen<ItemSettingsViewState, NoEvents, ItemSettingsActions, ItemSettingsRouter, ItemSettingsViewModel>(
        viewModelClass = ItemSettingsViewModel::class,
    ) {

    override val view: StrataView<ItemSettingsViewState, NoEvents, ItemSettingsActions> = ItemSettingsView()

    override fun createViewModel(): ItemSettingsViewModel {
        return ItemSettingsViewModel(ItemSettingsFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemSettingsRouter {
        return ItemSettingsRouter(navigator, logger)
    }
}
