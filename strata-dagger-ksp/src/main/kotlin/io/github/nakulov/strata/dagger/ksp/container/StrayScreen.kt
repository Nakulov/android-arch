package io.github.nakulov.strata.dagger.ksp.container

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Экран, которому нужны данные контейнера, а контейнер есть только в других стеках: containerStacks. container —
// ViewModel контейнера.
internal data class StrayScreen(
    val screen: RouteEntry,
    val container: ClassName,
    val containerStacks: List<ClassName>,
) {

    val message: String
        get() {
            val route = screen.route
            val screenStack = screen.stack
            val stacks = containerStacks.joinToString { stack -> stack.simpleName }
            return "Экран ${route.simpleName} объявлен в ${screenStack.simpleName}, а его контейнер с " +
                "${container.simpleName} — в $stacks: укажи один стек"
        }
}
