package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.ResultRoute

/**
 * Маршрут, который в тесте возвращает фейковый контракт экрана.
 *
 * ### Когда
 * Тест проверяет, какой экран другого модуля открыли и с каким входом. Настоящий маршрут этому модулю не виден.
 *
 * ### Как работает
 * Подходит контракту с любым результатом. Не помечен `@Serializable`, поэтому в `Screens` его не регистрируют, а
 * команды проверяют через [RecordingNavigator].
 *
 * ### Пример
 * ```
 * val filter = FilterContract { input -> FakeContractRoute(input) }
 * // …
 * navigator.commands shouldBe listOf(
 *     NavigationCommand.Push(route = FakeContractRoute(FilterInput(category))),
 * )
 * ```
 *
 * @param I вход контракта
 * @property input вход, с которым открыли экран
 */
public data class FakeContractRoute<I>(
    public val input: I,
) : ResultRoute<Nothing>
