package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.coroutines.flow.Flow

/**
 * Результат, который запись получила от снятого над ней экрана (`Pop(result)`): [takeResult] отдаёт его один раз
 * и очищает, [hasPendingResult] сообщает, что результат ждёт. Экран под диалогом виден и `onVisible` не получает —
 * `strata-screen` забирает результат по этому сигналу, пока экран виден.
 */
public interface NavigationResultReceiver {

    public val hasPendingResult: Flow<Boolean>

    public fun takeResult(): NavigationResult?
}
