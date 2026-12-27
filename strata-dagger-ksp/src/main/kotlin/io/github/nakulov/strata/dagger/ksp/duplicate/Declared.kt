package io.github.nakulov.strata.dagger.ksp.duplicate

import com.squareup.kotlinpoet.ClassName

// Что объявлено и где: name — полное имя маршрута или контракта, entry — объявления, например `search.searchEntry`.
internal data class Declared(
    val kind: DeclaredKind,
    val name: String,
    val entry: String,
    // null — у контракта: он один на приложение, а не на стек.
    val stack: ClassName? = null,
) {

    // Одинаковый ключ у двух объявлений — повтор: один маршрут в разных стеках не повтор.
    val key: Triple<DeclaredKind, String, ClassName?>
        get() = Triple(
            kind,
            name,
            stack,
        )
}
