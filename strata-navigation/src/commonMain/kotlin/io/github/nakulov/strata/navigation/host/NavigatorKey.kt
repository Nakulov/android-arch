package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavMetadataKey
import io.github.nakulov.strata.navigation.holder.Navigator

/**
 * Ключ метаданных, по которому своя `SceneStrategy` получает [Navigator] записи.
 *
 * ### Когда
 * Стратегия сама закрывает экран, например после анимации. `Pop` этого [Navigator] закроет только свой экран: если он
 * уже закрыт или перекрыт другим, команда не выполнится. `onBack` из `SceneStrategyScope` закрыл бы любой верхний
 * экран.
 *
 * ### Пример
 * ```
 * entry.metadata[NavigatorKey]?.execute(NavigationCommand.Pop())
 * ```
 */
public object NavigatorKey : NavMetadataKey<Navigator>
