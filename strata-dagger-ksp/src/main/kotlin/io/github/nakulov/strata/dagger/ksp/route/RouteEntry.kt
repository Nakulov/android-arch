package io.github.nakulov.strata.dagger.ksp.route

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
import io.github.nakulov.strata.dagger.ksp.duplicate.DeclaredKind

// Какой маршрут объявлен и где: entry — полное имя объявления, например `search.searchEntry`.
internal data class RouteEntry(
    val route: ClassName,
    val entry: String,
    val stack: ClassName,
    // Полное имя ViewModel контейнера: своей, если экран сам контейнер, и той, данные которой экрану нужны.
    val ownContainer: String? = null,
    val parentContainer: String? = null,
) {

    val declared: Declared
        get() = Declared(
            kind = DeclaredKind.ROUTE,
            name = route.canonicalName,
            entry = entry,
            stack = stack,
        )
}
