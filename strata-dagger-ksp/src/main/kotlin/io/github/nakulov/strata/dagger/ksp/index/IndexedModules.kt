package io.github.nakulov.strata.dagger.ksp.index

import io.github.nakulov.strata.dagger.ksp.duplicate.Declared

// Всё, что попадает в приложение само: экраны и контракты.
internal data class IndexedModules(
    val screens: Set<IndexedScreen>,
    val contracts: Set<IndexedContract>,
) {

    val declared: List<Declared>
        get() = screens.map { screen -> screen.routeEntry }
            .map { routeEntry -> routeEntry.declared } + contracts.map { contract -> contract.declared }
}
