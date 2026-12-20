package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ItemDetailAction : Action {

    data object Increment : ItemDetailAction, Wish

    data object OpenSettings : ItemDetailAction, Wish
}
