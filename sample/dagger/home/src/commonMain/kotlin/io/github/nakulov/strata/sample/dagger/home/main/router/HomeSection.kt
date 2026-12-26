package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.Route

// Route, а не маршрут каталога: маршруты разделов — internal в своих модулях.
internal data class HomeSection(
    val title: String,
    val route: Route,
)
