package io.github.nakulov.strata.sample.tabs.shell.view.model

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewState

// Только надписи: состав вкладок и активную View берёт из ContainerScope.
internal data class TabsViewState(
    val titles: Map<Route, String>,
) : ViewState
