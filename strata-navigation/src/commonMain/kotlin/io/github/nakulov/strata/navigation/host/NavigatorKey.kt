package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavMetadataKey
import io.github.nakulov.strata.navigation.holder.Navigator

/**
 * Ключ метаданных записи: `entry.metadata[NavigatorKey]` — `Navigator` этой записи для своей `SceneStrategy`. Экран
 * внутри записи берёт [LocalNavigator]; стратегия показа рисует вокруг записи, где его ещё нет. `Pop` этим
 * `Navigator` снимает именно эту запись: запись уже снята или над ней открыт другой экран — `NotExecuted`.
 * `onBack` из `SceneStrategyScope` снимает верхнюю запись, какой бы она ни была.
 */
public object NavigatorKey : NavMetadataKey<Navigator>
