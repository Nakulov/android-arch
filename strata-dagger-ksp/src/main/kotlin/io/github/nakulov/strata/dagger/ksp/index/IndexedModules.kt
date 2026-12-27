package io.github.nakulov.strata.dagger.ksp.index

import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Всё, что попадает в приложение само: экраны и контракты.
internal data class IndexedModules(
    val screens: Set<IndexedScreen>,
    val contracts: Set<IndexedContract>,
) {

    val routeEntries: List<RouteEntry>
        get() = screens.map { screen -> screen.routeEntry }

    val declared: List<Declared>
        get() = routeEntries.map { routeEntry -> routeEntry.declared } +
            contracts.map { contract -> contract.declared }
}
