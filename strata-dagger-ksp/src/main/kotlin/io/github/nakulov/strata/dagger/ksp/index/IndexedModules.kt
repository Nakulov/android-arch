package io.github.nakulov.strata.dagger.ksp.index

// Всё, что попадает в приложение само: экраны и контракты.
internal data class IndexedModules(
    val screens: Set<IndexedScreen>,
    val contracts: Set<IndexedContract>,
)
