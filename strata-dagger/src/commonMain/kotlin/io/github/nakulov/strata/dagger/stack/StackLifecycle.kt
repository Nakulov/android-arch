package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Сообщает общему объекту стека, что стек закрыт. Объект получает его через `@Inject`.
 *
 * ### Как работает
 * Стек закрыт, когда закрыты его Activity или окно. Поворот стек не закрывает. Подписчики вызываются после того, как
 * отпущены все экраны стека, в порядке подписки и один раз. При убийстве процесса они не вызываются.
 *
 * ### Пример
 * ```
 * @StackScope
 * class SearchSession
 * @Inject constructor(
 *     lifecycle: StackLifecycle,
 *     connection: SearchConnection,
 * ) {
 *
 *     init {
 *         lifecycle.onClose { connection.close() }
 *     }
 * }
 * ```
 */
public class StackLifecycle
@StrataDaggerGeneratedApi
public constructor() {

    private val closeActions = mutableListOf<() -> Unit>()

    private var isClosed = false

    /**
     * Подписывает на закрытие стека. Вызывается на главном потоке.
     *
     * ### Пример
     * ```
     * lifecycle.onClose { connection.close() }
     * ```
     *
     * @param closeAction что сделать при закрытии; если стек уже закрыт, вызывается сразу
     */
    public fun onClose(closeAction: () -> Unit) {
        if (isClosed) {
            closeAction()
        } else {
            closeActions += closeAction
        }
    }

    internal fun close() {
        isClosed = true
        closeActions.forEach { closeAction -> closeAction() }
        closeActions.clear()
    }
}
