package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route

/**
 * Стратегия «список + деталь» для `StrataNavHost(sceneStrategies = …)`: на окне от 840 dp экран с
 * `ListPanePresentation` и открытая над ним деталь с `DetailPanePresentation` стоят рядом, на узком — по одному.
 * «Назад» на любом окне снимает одну запись.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
public fun rememberListDetailStrategy(): SceneStrategy<Route> {
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    return remember(directive) { ListDetailSceneStrategy(directive) }
}
