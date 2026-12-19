package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import io.github.nakulov.strata.navigation.Route

/**
 * Маршруты экранов, открытых над текущим в его стеке, снизу вверх. Вне [StrataNavHost] — пустой список.
 *
 * ### Когда
 * Список подсвечивает открытый элемент. Подсветка верна и после «назад», и после восстановления, потому что значение
 * берётся из дерева навигации.
 *
 * ### Как работает
 * Видны эти экраны или нет, не учитывается. Экраны других стеков сюда не входят.
 *
 * ### Пример
 * ```
 * val openItem = LocalRoutesAbove.current
 *     .filterIsInstance<FoundItemRoute>()
 *     .firstOrNull()
 * ```
 */
public val LocalRoutesAbove: ProvidableCompositionLocal<List<Route>> = compositionLocalOf { emptyList() }
