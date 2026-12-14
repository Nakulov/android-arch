package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.ui.NavDisplay
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder

/**
 * Рисует дерево навигации [holder] через Navigation 3: у каждой записи дерева — свои ViewModel и `rememberSaveable`,
 * запись фоновой вкладки хранит их, пока она в дереве. «Назад» и predictive back — `holder.back()`; на корне «назад»
 * уходит платформе. [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы. Записи видят
 * lifecycle владельца хоста — [LocalNavHostLifecycleOwner].
 */
@Composable
public fun StrataNavHost(
    holder: NavigationHolder,
    modifier: Modifier = Modifier,
    sceneStrategies: List<SceneStrategy<Route>> = emptyList(),
    transitions: StrataTransitions = StrataTransitions.default,
) {
    val state by holder.state
        .collectAsState()
    val entryFactory = remember(holder) { HostEntryFactory(holder) }
    val treeEntries = rememberTreeNavEntries(state, entryFactory)
    val entriesById = treeEntries.associateBy { entry -> entry.contentKey }
    val visibleEntries = state.getVisibleEntries()
        .map { entry -> entriesById.getValue(entry.id) }
    val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
    val hostLifecycleOwner = LocalLifecycleOwner.current
    CompositionLocalProvider(LocalNavHostLifecycleOwner provides hostLifecycleOwner) {
        NavDisplay(
            entries = visibleEntries,
            modifier = modifier,
            sceneStrategies = listOf(sceneStrategy),
            transitionSpec = transitions.forwardFunction,
            popTransitionSpec = transitions.backwardFunction,
            predictivePopTransitionSpec = transitions.predictiveBackFunction,
            onBack = { holder.back() },
        )
    }
}
