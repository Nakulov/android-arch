package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.NavigationResult

/**
 * Результат, который запись получила от снятого над ней экрана (`Pop(result)`): [takeResult] отдаёт его один раз
 * и очищает. Вызывает `strata-screen` при показе экрана.
 */
public fun interface NavigationResultReceiver {

    public fun takeResult(): NavigationResult?
}
