package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route

// Исключение KT-KIT-3, согласовано с пользователем 2026-12-13: ручной фейк вместо mockk — число вызовов стратегии
// зависит от перекомпозиций, поэтому mockk с verifySequence (KT-KIT-4) неприменим.
// Исключение KT-TEST-6: стратегия запоминает, о скольких записях хост её спросил, и отдаёт решение следующей.
// Множество, а не счётчик вызовов: хост спрашивает стратегию при каждой перекомпозиции.
class PassSceneStrategy : SceneStrategy<Route> {

    val requestedSizes: Set<Int>
        get() = receivedSizes.toSet()

    private val receivedSizes = mutableSetOf<Int>()

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
        receivedSizes += entries.size
        return null
    }
}
