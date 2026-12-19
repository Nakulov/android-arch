package io.github.nakulov.strata.sample.windows.main.feature.windows.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface WindowsAction : Action {

    data class ChangeText(
        val text: String,
    ) : WindowsAction,
        Wish

    data object ShowDialog : WindowsAction, Wish

    data object OpenPage : WindowsAction, Wish

    data object OpenWindow : WindowsAction, Wish
}
