package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route

/**
 * Создаёт стратегию, которая на широком окне ставит список и деталь рядом.
 *
 * ### Как работает
 * Широкое окно — от 840 dp. На нём рядом стоят экран с `ListPanePresentation` и открытая над ним деталь с
 * `DetailPanePresentation`. На узком окне экраны открываются по одному. «Назад» в обоих случаях закрывает один экран.
 *
 * ### Пример
 * ```
 * StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy()))
 * ```
 *
 * @return стратегия для `StrataNavHost`; меняется вместе с размером окна
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
public fun rememberListDetailStrategy(): SceneStrategy<Route> {
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    return remember(directive) { ListDetailSceneStrategy(directive) }
}
