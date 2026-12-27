package io.github.nakulov.strata.dagger.ksp.container

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Экран, которому нужны данные контейнера, а контейнер есть только в других стеках: containerStacks. container —
// полное имя ViewModel контейнера.
internal data class StrayScreen(
    val screen: RouteEntry,
    val container: String,
    val containerStacks: List<ClassName>,
) {

    val message: String
        get() {
            val containerName = container.substringAfterLast(delimiter = ".")
            val stacks = containerStacks.joinToString { stack -> stack.simpleName }
            return "Экран ${screen.route.simpleName} объявлен в ${screen.stack.simpleName}, а его контейнер с " +
                "$containerName — в $stacks: укажи один стек"
        }
}
