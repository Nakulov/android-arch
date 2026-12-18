package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route

private const val PANE_COUNT = 2

internal class ListDetailSceneStrategy(
    private val directive: PaneScaffoldDirective,
) : SceneStrategy<Route> {

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
        if (directive.maxHorizontalPartitions < PANE_COUNT) return null
        return findListDetailPanes(entries)?.let { panes ->
            val previousEntries = entries.dropLast(n = 1)
            ListDetailScene(
                panes = panes,
                previousEntries = previousEntries,
                previousDetail = findListDetailPanes(previousEntries)?.detail,
                directive = directive,
                onBackAction = onBack,
            )
        }
    }
}
