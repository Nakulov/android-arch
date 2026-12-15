package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.ResultRoute

/**
 * Маршрут фейкового контракта для теста Router: `ItemContract { input -> FakeContractRoute(input) }`; тест
 * сравнивает `Push(route = FakeContractRoute(ItemInput(…)))` — проверяет и экран, и вход. Подходит и контракту с
 * результатом. Не `@Serializable`: для Router с `RecordingNavigator`, в `Screens` не регистрируется.
 */
public data class FakeContractRoute<I>(
    public val input: I,
) : ResultRoute<Nothing>
