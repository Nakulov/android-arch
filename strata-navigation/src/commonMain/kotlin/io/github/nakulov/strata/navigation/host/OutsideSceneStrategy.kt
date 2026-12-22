package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.OutsidePresentation

// Верхнюю запись чужой Activity показывает поверх остальных. Под ней должен быть экран — этого требует OverlayScene:
// единственная запись стека показывается на всё окно следующей стратегией.
internal class OutsideSceneStrategy : SceneStrategy<Route> {

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
        val previousEntries = entries.dropLast(n = 1)
        if (previousEntries.isEmpty()) return null
        val entry = entries.last()
        return entry.metadata[OutsidePresentation.Key]
            ?.let { _ -> OutsideScene(entry, previousEntries) }
    }
}
