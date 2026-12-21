package io.github.nakulov.strata.navigation.host.saving

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route

// Отступление от KT-KIT-3, как у PairSceneStrategy: стратегия должна собирать настоящую сцену.
class CountSceneStrategy : SceneStrategy<Route> {

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route> {
        return CountScene(entry = entries.last(), previousEntries = entries.dropLast(n = 1))
    }
}
