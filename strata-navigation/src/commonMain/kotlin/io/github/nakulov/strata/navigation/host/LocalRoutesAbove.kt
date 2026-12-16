package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import io.github.nakulov.strata.navigation.Route

/**
 * Маршруты над записью в её стеке, снизу вверх, — из дерева навигации: список подсвечивает открытый над ним элемент,
 * и подсветка верна после «назад», ссылки и восстановления. Видны эти экраны или нет, не учитывается; записи других
 * стеков не входят. Вне `StrataNavHost` (превью, тест экрана) — пустой список.
 */
public val LocalRoutesAbove: ProvidableCompositionLocal<List<Route>> = compositionLocalOf { emptyList() }
