package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.navigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.log.createPlatformLogger
import io.github.nakulov.strata.navigation.screen.Screens

private const val NO_OWNER = "Нет LocalViewModelStoreOwner: держатель навигации создаётся в Activity или окне"

/**
 * Возвращает держатель навигации Activity или окна, в котором идёт композиция.
 *
 * ### Когда
 * Обычный способ создать держатель для [StrataNavHost]. Вне композиции есть `navigationHolder`.
 *
 * ### Как работает
 * Держатель создаётся один раз и переживает поворот, а стек — ещё и убийство процесса. Если стек не удалось прочитать,
 * он начинается со [start], а в лог пишется предупреждение.
 *
 * ### Пример
 * ```
 * val holder = rememberNavigationHolder(screens, start = SearchRoute)
 * StrataNavHost(holder)
 * ```
 *
 * @param screens экраны приложения
 * @param start маршрут первого экрана; не используется, если стек восстановлен
 * @param logger куда держатель пишет предупреждения; по умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android,
 * `System.err` на десктопе
 * @return держатель, общий для всех вызовов в этой Activity или окне
 * @throws IllegalStateException если в композиции нет `LocalViewModelStoreOwner`
 */
@Composable
public fun rememberNavigationHolder(
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger = createPlatformLogger(),
): NavigationHolder {
    val owner = checkNotNull(LocalViewModelStoreOwner.current) { NO_OWNER }
    return remember(owner) {
        navigationHolder(
            owner = owner,
            screens = screens,
            start = start,
            logger = logger,
        )
    }
}
