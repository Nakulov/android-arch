package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder

/**
 * Рисует дерево навигации [holder] через Navigation 3: у каждой записи дерева — свои ViewModel и `rememberSaveable`,
 * запись фоновой вкладки хранит их, пока она в дереве. «Назад» и predictive back — `holder.back()`; на корне
 * контейнера с нестартовой вкладкой «назад» возвращает на стартовую, на корне без контейнера — уходит платформе.
 * Поведение на корне решает приложение: свой `NavigationBackHandler` в окне до `StrataNavHost` получает «назад»,
 * когда стеку некуда возвращаться; без него на Android работает система, на десктопе — ничего. Обработчик
 * приложения регистрируется раньше хоста: диспетчер отдаёт «назад» последнему добавленному включённому
 * обработчику, и обработчик, добавленный позже (например, пересозданный по смене ключа), перехватит «назад» у
 * стека. Клавиши «назад» хост не привязывает: на десктопе Esc уходит в «назад» по правилу Compose Multiplatform,
 * если его не взял элемент в фокусе; другие клавиши и кнопку мыши «назад» привязывает приложение. У каждого окна —
 * свой держатель (`rememberNavigationHolder` в окне) и свой хост.
 * [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы. Записи видят lifecycle владельца
 * хоста — [LocalNavHostLifecycleOwner]. Экран вкладки контейнера — внутри оболочки контейнера, вложенный — в оболочке
 * каждого; диалог — поверх, без оболочки.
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
    val visibleEntries = treeEntries.visibleEntries
    // Декоратор один на хост: NavDisplay не пересчитывает сцены по смене декоратора, поэтому оболочки он читает из
    // State при отрисовке.
    val shellsState = rememberUpdatedState(treeEntries.shellsByContentKey)
    val sceneDecorator = remember(shellsState) { createContainerSceneDecorator(shellsState) }
    val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
    // NavDisplay включает свой «назад», только когда видимых записей больше одной; на корне контейнера видима одна,
    // и «назад» на стартовую вкладку решает дерево — без предпросмотра жеста.
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = visibleEntries.size == 1 && holder.canGoBack(state),
        onBackCompleted = { holder.back() },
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
                entries = visibleEntries,
                modifier = modifier.then(rootModifier),
                sceneStrategies = listOf(sceneStrategy),
                sceneDecoratorStrategies = listOf(sceneDecorator),
                transitionSpec = { createSceneTransform(transitions.forwardFunction) },
                popTransitionSpec = { createSceneTransform(transitions.backwardFunction) },
                predictivePopTransitionSpec = transitions.predictiveBackFunction,
                onBack = { holder.back() },
            )
        }
    }
}
