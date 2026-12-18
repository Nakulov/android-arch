package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route

// Ключ — список: смена детали меняет содержимое той же сцены, и NavDisplay её не анимирует — список стоит на месте,
// анимирует только DetailPane.
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal data class ListDetailScene(
    private val panes: ListDetailPanes,
    override val previousEntries: List<NavEntry<Route>>,
    private val previousDetail: NavEntry<Route>?,
    private val directive: PaneScaffoldDirective,
    private val onBackAction: () -> Unit,
) : Scene<Route> {

    override val key: Any = panes.list
        .contentKey
    override val entries: List<NavEntry<Route>> = listOfNotNull(panes.list, panes.detail)
    override val content: @Composable () -> Unit = {
        ListDetailPaneScaffold(
            directive = directive,
            value = ThreePaneScaffoldValue(
                primary = PaneAdaptedValue.Expanded,
                secondary = PaneAdaptedValue.Expanded,
                tertiary = PaneAdaptedValue.Hidden,
            ),
            listPane = {
                Box {
                    panes.list
                        .Content()
                }
            },
            detailPane = {
                Box {
                    DetailPane(
                        detail = panes.detail,
                        previousDetail = previousDetail,
                        placeholderAction = panes.presentation
                            .placeholderAction,
                        onBackAction = onBackAction,
                    )
                }
            },
        )
    }
}
