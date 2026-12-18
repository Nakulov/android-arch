package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.navigation3.runtime.NavEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation

// presentation — у списка: заглушка, которая стоит справа без detail, своя у каждого списка.
internal data class ListDetailPanes(
    val list: NavEntry<Route>,
    val presentation: ListPanePresentation,
    val detail: NavEntry<Route>? = null,
)
