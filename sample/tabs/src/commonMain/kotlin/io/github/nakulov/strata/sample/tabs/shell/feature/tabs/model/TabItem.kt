package io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model

import io.github.nakulov.strata.navigation.Route

// Route, а не маршрут страницы: оболочка не зависит от экранов, которые стоят внутри неё.
internal data class TabItem(
    val title: String,
    val route: Route,
)
