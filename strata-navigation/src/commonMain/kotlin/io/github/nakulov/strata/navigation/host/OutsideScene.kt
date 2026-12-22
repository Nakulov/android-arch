package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import io.github.nakulov.strata.navigation.Route

// Запись чужой Activity поверх предыдущих: её содержимое только запускает Activity, предыдущие остаются видны.
internal class OutsideScene(
    entry: NavEntry<Route>,
    override val previousEntries: List<NavEntry<Route>>,
) : OverlayScene<Route> {

    override val key: Any = entry.contentKey
    override val entries: List<NavEntry<Route>> = listOf(entry)
    override val overlaidEntries: List<NavEntry<Route>> = previousEntries
    override val content: @Composable () -> Unit = { entry.Content() }
}
