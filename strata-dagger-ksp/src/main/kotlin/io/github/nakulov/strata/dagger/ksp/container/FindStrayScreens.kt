package io.github.nakulov.strata.dagger.ksp.container

import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Контейнера нет ни в одном стеке — не ошибка стека: его модуль может быть ещё не подключён.
internal fun findStrayScreens(screens: List<RouteEntry>): List<StrayScreen> {
    val stacksByContainer = screens.filter { screen -> screen.ownContainer != null }
        .groupBy(
            keySelector = { screen -> screen.ownContainer },
            valueTransform = { screen -> screen.stack },
        )
    return screens.mapNotNull { screen ->
        screen.parentContainer
            ?.let { container ->
                val stacks = stacksByContainer[container].orEmpty()
                val stray = StrayScreen(
                    screen = screen,
                    container = container,
                    containerStacks = stacks.distinct()
                        .sorted(),
                )
                stray.takeIf { _ -> stacks.isNotEmpty() && screen.stack !in stacks }
            }
    }
}
