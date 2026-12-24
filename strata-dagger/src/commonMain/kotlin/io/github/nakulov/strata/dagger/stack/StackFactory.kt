package io.github.nakulov.strata.dagger.stack

/**
 * Создаёт стек [STACK]. Фабрику даёт компонент приложения с `@StrataApp`.
 *
 * ### Как работает
 * Каждый вызов [create] даёт новый стек, поэтому результат хранят: в Activity — через `by lazy`, в `@Composable` —
 * через `remember`.
 *
 * ### Пример
 * ```
 * class MainActivity : ComponentActivity() {
 *
 *     private val screens: Screens by lazy {
 *         appComponent.getMainStack()
 *             .create()
 *             .screens
 *     }
 * }
 * ```
 *
 * @param STACK какой стек создаётся, например [MainStack]
 */
public fun interface StackFactory<STACK> {

    /**
     * Создаёт новый стек.
     *
     * @return стек с готовым набором экранов
     */
    public fun create(): StrataStack
}
