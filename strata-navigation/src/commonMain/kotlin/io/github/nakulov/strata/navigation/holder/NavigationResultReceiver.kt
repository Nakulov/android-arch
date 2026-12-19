package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.coroutines.flow.Flow

/**
 * Отдаёт экрану результат, который вернул закрытый экран.
 *
 * ### Когда
 * Экран не использует готовый базовый экран из `strata-screen`, который забирает результат сам.
 * Приёмник своего экрана — `LocalResultReceiver`.
 */
public interface NavigationResultReceiver {

    /**
     * Ждёт ли экран незабранный результат. Становится `true`, когда результат пришёл, и `false`, когда его забрали.
     * По нему результат забирает и экран, который всё время был виден, например под диалогом.
     */
    public val hasPendingResult: Flow<Boolean>

    /**
     * Забирает результат. Отдаёт его один раз: следующий вызов вернёт `null`.
     *
     * @return результат; `null` — его нет или он уже забран
     */
    public fun takeResult(): NavigationResult?
}
