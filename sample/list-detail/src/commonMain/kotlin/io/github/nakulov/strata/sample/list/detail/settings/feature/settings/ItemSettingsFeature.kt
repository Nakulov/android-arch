package io.github.nakulov.strata.sample.list.detail.settings.feature.settings

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsState
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsNavigation

private const val TITLE = "Настройки поверх элемента"

// Фича настроек: закрытие — News в Router. О том, что под экраном лежит элемент, фича не знает.
internal class ItemSettingsFeature :
    Feature<ItemSettingsAction, ItemSettingsState, ItemSettingsAction, ItemSettingsNavigation>(
        initialState = ItemSettingsState(title = TITLE),
        actor = ItemSettingsActor(),
        reducer = { state, _ -> state },
        postProcessor = createReactions {
            on<ItemSettingsAction.Close> { _, _ -> out(ItemSettingsNavigation.Closed) }
        },
    )
