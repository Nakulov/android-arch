package io.github.nakulov.strata.navigation.host

import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route

// Диалог и чужая Activity — первыми: их записи показываются поверх при любых своих стратегиях; остальное — стратегии
// приложения по порядку, затем экран целиком (стратегия NavDisplay по умолчанию).
internal fun createSceneStrategy(strategies: List<SceneStrategy<Route>>): SceneStrategy<Route> {
    val dialogStrategy: SceneStrategy<Route> = DialogSceneStrategy()
    val builtInStrategy = dialogStrategy then OutsideSceneStrategy()
    return strategies.fold(builtInStrategy) { combined, strategy -> combined then strategy }
}
