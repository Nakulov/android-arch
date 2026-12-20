package io.github.nakulov.strata.sample.list.detail.settings.feature.settings

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsState

// Пример без загрузки: Effect — само действие.
internal class ItemSettingsActor : Actor<ItemSettingsAction, ItemSettingsState, ItemSettingsAction>() {

    init {
        handle<ItemSettingsAction.Close>(PassThroughHandler())
    }
}
