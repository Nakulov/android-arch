package io.github.nakulov.strata.dagger.ksp.duplicate

// Что объявлено и где: name — полное имя маршрута или контракта, entry — объявления, например `search.searchEntry`.
internal data class Declared(
    val kind: DeclaredKind,
    val name: String,
    val entry: String,
)
