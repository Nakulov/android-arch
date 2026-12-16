package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route

private const val PAIR_SIZE = 2

// Ручная реализация вместо mockk (отступление от KT-KIT-3): стратегия должна собирать настоящую сцену `PairScene`.
// Две верхние записи одного стека рядом — как список и деталь на широком окне, без зависимости от adaptive.
class PairSceneStrategy : SceneStrategy<Route> {

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
        val pair = entries.takeLast(PAIR_SIZE)
        val stacks = pair.map { entry -> entry.metadata[StackKey] }
        if (pair.size < PAIR_SIZE || stacks.first() != stacks.last()) return null
        return PairScene(entries = pair, previousEntries = entries.dropLast(n = 1))
    }
}
