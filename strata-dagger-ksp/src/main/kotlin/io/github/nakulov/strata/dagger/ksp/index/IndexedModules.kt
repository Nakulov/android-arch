package io.github.nakulov.strata.dagger.ksp.index

import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
import io.github.nakulov.strata.dagger.ksp.injected.InjectedClass
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Всё, что приложение знает о модулях: экраны, контракты и Activity попадают в него сами, а по классам с @Inject и
// полным именам использованных классов оно находит забытые.
internal data class IndexedModules(
    val screens: Set<IndexedScreen>,
    val contracts: Set<IndexedContract>,
    val activities: Set<IndexedActivity>,
    val injected: Set<InjectedClass>,
    val used: Set<String>,
) {

    val routeEntries: List<RouteEntry>
        get() = screens.map { screen -> screen.routeEntry }

    val declared: List<Declared>
        get() = routeEntries.map { routeEntry -> routeEntry.declared } +
            contracts.map { contract -> contract.declared }

    operator fun plus(other: IndexedModules): IndexedModules {
        return IndexedModules(
            screens = screens + other.screens,
            contracts = contracts + other.contracts,
            activities = activities + other.activities,
            injected = injected + other.injected,
            used = used + other.used,
        )
    }
}
