package io.github.nakulov.strata.sample.list.detail.shell.view.model

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewState

// Только надписи: состав вкладок и активную View берёт из ContainerScope.
internal data class ListDetailShellViewState(
    val titles: Map<Route, String>,
) : ViewState
