package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.runtime.State
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.NavigatorKey
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.material3.style.BottomSheetStyle

private const val NO_NAVIGATOR = "Нет Navigator в метаданных записи: sheet показан вне StrataNavHost"

// Верхнюю запись с BottomSheetPresentation показывает в sheet поверх остальных. Под sheet должен быть экран — этого
// требует OverlayScene: единственная запись стека показывается на всё окно следующей стратегией.
internal class BottomSheetSceneStrategy(
    private val styleState: State<BottomSheetStyle>,
) : SceneStrategy<Route> {

    override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
        val previousEntries = entries.dropLast(n = 1)
        if (previousEntries.isEmpty()) return null
        val entry = entries.last()
        return entry.metadata[BottomSheetPresentation.Key]?.let { presentation ->
            BottomSheetScene(
                entry = entry,
                previousEntries = previousEntries,
                presentation = presentation,
                styleState = styleState,
                closer = BottomSheetCloser(checkNotNull(entry.metadata[NavigatorKey]) { NO_NAVIGATOR }),
            )
        }
    }
}
