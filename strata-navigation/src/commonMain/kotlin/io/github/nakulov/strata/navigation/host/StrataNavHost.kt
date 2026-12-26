package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.ui.NavDisplay
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.transition.TransitionSelector
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Рисует экраны из держателя навигации.
 *
 * ### Когда
 * Один хост на Activity или окно, у каждого окна свой держатель.
 *
 * ### Как работает
 * Экран хранит ViewModel и `rememberSaveable`, пока он есть в дереве навигации, даже в фоновом стеке контейнера.
 * «Назад» закрывает верхний экран, а с первого экрана не первого стека ведёт туда, куда задано `StackBack` контейнера.
 *
 * Когда возвращаться некуда, «назад» получает приложение: через `NavigationBackHandler`, добавленный раньше хоста.
 * Добавленный позже обработчик перехватит «назад» у стека. Без своего обработчика Android закроет приложение, а на
 * десктопе ничего не произойдёт. Клавишу и кнопку мыши «назад», кроме Esc на десктопе, подключает само приложение.
 *
 * ### Пример
 * ```
 * setContent {
 *     val holder = rememberNavigationHolder(screens, start = SearchRoute)
 *     StrataNavHost(holder)
 * }
 * ```
 *
 * @param holder держатель навигации этого окна
 * @param modifier модификатор области, в которой рисуются экраны
 * @param sceneStrategies свои способы показа экранов по порядку проверки; диалог проверяется раньше них. По умолчанию
 * экраны открываются на всё окно
 * @param transitions анимации переходов экранов, у которых нет своей; по умолчанию — растворение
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
    val containerOwners = remember(holder) { ContainerOwners() }
    val entryFactory = remember(holder) { HostEntryFactory(holder, containerOwners) }
    val treeEntries = rememberTreeNavEntries(state, entryFactory)
    // Не onDispose контента контейнера: оболочка при переходе рисуется в двух сценах, уход одной — не уход контейнера.
    SideEffect { containerOwners.retainIn(state) }
    val transitionSelector = remember(holder, transitions) { TransitionSelector(holder, transitions) }
    val sceneState = rememberHostSceneState(
        treeEntries,
        sceneStrategies,
        onBackAction = { holder.back() },
    )
    val sceneEventState = rememberNavigationEventState(sceneState)
    HostBackHandlers(
        holder = holder,
        state = state,
        sceneState = sceneState,
        sceneEventState = sceneEventState,
    )
    val hostLifecycleOwner = LocalLifecycleOwner.current
    // SharedTransitionScope без своего layout: модификатор хоста остаётся у NavDisplay. В NavDisplay область не
    // передаётся — иначе Nav3 обернёт каждую запись в sharedElement, а общий элемент нужен только панели.
    SharedTransitionScope { rootModifier ->
        val panelTransition = remember(this) { ContainerPanelTransition(this) }
        CompositionLocalProvider(
            LocalNavHostLifecycleOwner provides hostLifecycleOwner,
            LocalContainerPanelTransition provides panelTransition,
        ) {
            NavDisplay(
                sceneState = sceneState,
                navigationEventState = sceneEventState,
                modifier = modifier.then(rootModifier),
                transitionSpec = { createForwardTransform(transitionSelector) },
                popTransitionSpec = { createBackwardTransform(transitionSelector) },
                predictivePopTransitionSpec = { swipeEdge ->
                    createPredictiveBackTransform(transitionSelector, swipeEdge)
                },
            )
        }
    }
}
