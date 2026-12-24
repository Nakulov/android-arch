package io.github.nakulov.strata.dagger.ksp.index

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Экран, каким его знает указатель: модуль Dagger и объявленный маршрут.
internal data class IndexedScreen(
    val module: ClassName,
    val routeEntry: RouteEntry,
)
