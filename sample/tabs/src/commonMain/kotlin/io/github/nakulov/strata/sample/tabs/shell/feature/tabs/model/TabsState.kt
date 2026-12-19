package io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model

// Не сохраняется: вкладки с надписями заданы при регистрации и не меняются.
internal data class TabsState(
    val tabs: List<TabItem>,
)
