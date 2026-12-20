package io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model

import io.github.nakulov.strata.navigation.Route

// Route, а не маршрут списка: оболочка не зависит от экранов, которые стоят внутри неё.
internal data class TabItem(
    val title: String,
    val route: Route,
)
