package io.github.nakulov.strata.navigation.host.saving

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand

const val OUTER_SAVEABLE_ZERO = "Внешний · rememberSaveable: 0"
const val OUTER_SAVEABLE_ONE = "Внешний · rememberSaveable: 1"
const val INNER_SAVEABLE_ZERO = "Внутренний · rememberSaveable: 0"
const val INNER_SAVEABLE_ONE = "Внутренний · rememberSaveable: 1"
const val LAYOUT_ZERO = "Раскладка: 0"
const val LAYOUT_ONE = "Раскладка: 1"

// Экран на всё окно поверх контейнера: сцен оболочки не остаётся.
fun makeCoverCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Home)
}
