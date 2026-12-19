package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.navigation.Route

/**
 * Открывает новое окно приложения со стеком от [open]`(start)`. Открытие окна — не команда навигации: окно, его
 * держатель и хост создаёт приложение, у окна — свой стек.
 */
fun interface WindowOpener {

    fun open(start: Route)
}
