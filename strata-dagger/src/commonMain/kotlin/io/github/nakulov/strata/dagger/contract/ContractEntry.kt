package io.github.nakulov.strata.dagger.contract

import io.github.nakulov.strata.navigation.contract.ScreenContract

/**
 * Помечает функцию, которая создаёт контракт экрана. По ней `strata-dagger-ksp` создаёт модуль Dagger, который
 * отдаёт контракт приложению.
 *
 * ### Когда
 * Экран открывают из другого модуля через [ScreenContract]. Контракту нужна зависимость — вместо аннотации пишут
 * обычный модуль Dagger и подключают его к приложению.
 *
 * ### Как работает
 * Ставится на функцию верхнего уровня без параметров. Имя модуля — из имени функции: `createFilterContract` →
 * `CreateFilterContractModule`. В компонент приложения с `@StrataApp` модуль попадает сам, и контракт получает любой
 * экран. Один контракт объявляют один раз.
 *
 * Есть ли у маршрута из контракта экран, при сборке не проверяется: без экрана ошибка будет при переходе.
 *
 * ### Пример
 * ```
 * @ContractEntry
 * internal fun createFilterContract(): FilterContract {
 *     return FilterContract { input -> FilterRoute(input.category) }
 * }
 * ```
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
public annotation class ContractEntry
