package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route

private const val PAIR_SIZE = 2

// Исключение KT-TEST-6: две верхние записи рядом — как список и деталь на широком окне, без зависимости от adaptive.
class PairSceneStrategy : SceneStrategy<Route> {

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
        if (entries.size < PAIR_SIZE) return null
        return PairScene(entries = entries.takeLast(PAIR_SIZE), previousEntries = entries.dropLast(n = 1))
    }
}
