package io.github.nakulov.strata.navigation.contract

import io.github.nakulov.strata.navigation.Route

/**
 * Открытие экрана другого модуля: по входу [I] создаёт маршрут, класс которого вызывающий не видит — маршрут
 * `internal` в модуле экрана, реализация контракта там же. Контракт и вход объявляются в api-модуле экрана:
 * `fun interface ItemContract : ScreenContract<ItemInput>`; экран без входа — `ScreenContract<Unit>`. Вызывающий
 * получает контракт параметром и открывает экран командой `Push(route = contract.createRoute(input))`.
 */
public fun interface ScreenContract<I> {

    public fun createRoute(input: I): Route
}

/** Маршрут экрана без входа: `aboutContract.createRoute()`. */
public fun ScreenContract<Unit>.createRoute(): Route {
    return createRoute(Unit)
}
