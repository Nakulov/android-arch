package io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ItemSettingsAction : Action {

    data object Close : ItemSettingsAction, Wish
}
