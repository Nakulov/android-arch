package io.github.nakulov.strata.dagger.ksp.route

import com.squareup.kotlinpoet.ClassName

// Какой маршрут объявлен и где: entry — полное имя объявления, например `search.searchEntry`.
internal data class RouteEntry(
    val route: ClassName,
    val entry: String,
)
