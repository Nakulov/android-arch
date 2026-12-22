package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver
import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.visibility.VisibilityEffect
import io.github.nakulov.strata.screen.visibility.VisibleScenes
import kotlin.reflect.KClass

private const val VISIBLE_SCENES_KEY_PREFIX = "strata.visible.scenes."

// Общая часть хостов StrataScreen и StrataContainerScreen: всё, что не зависит от вида View. Хост вызывает её до
// View, поэтому ViewModel контейнера есть раньше вложенного экрана.
@OptIn(StrataScreenHostApi::class)
@Composable
internal fun <
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<*, *, ACTIONS, ROUTER>,
    > rememberConnectedViewModel(
    viewModelClass: KClass<VM>,
    viewModelSupplier: () -> VM,
    routerFunction: (Navigator, StrataScreenLogger) -> ROUTER,
): VM {
    val storage = viewModel { SavedStateHolder(createSavedStateHandle()) }
    // Восстановление — в фабрике, а не в эффекте подключения: View читает состояние уже в первом кадре.
    val factory = remember {
        viewModelFactory {
            addInitializer(viewModelClass) {
                val createdViewModel = viewModelSupplier()
                createdViewModel.restore(storage.handle)
                createdViewModel
            }
        }
    }
    val screenViewModel = viewModel(modelClass = viewModelClass, factory = factory)
    val router = rememberConnectedRouter(screenViewModel, routerFunction)
    val scenes = getVisibleScenes(viewModelClass, screenViewModel)
    var isVisible by remember { mutableStateOf(value = false) }
    VisibilityEffect(
        visibleAction = {
            scenes.show()
            isVisible = true
        },
        hiddenConsumer = { reason ->
            isVisible = false
            scenes.hide(reason)
        },
    )
    ResultEffect(
        isVisible = isVisible,
        receiver = LocalResultReceiver.current,
        resultConsumer = { result -> router.onResult(result, screenViewModel.actions) },
    )
    return screenViewModel
}

// Ключ — с классом ViewModel экрана: у экранов с разными ViewModel в одной записи счётчики свои.
@OptIn(StrataScreenHostApi::class)
@Composable
private fun getVisibleScenes(viewModelClass: KClass<*>, screenViewModel: StrataViewModel<*, *, *, *>): VisibleScenes {
    val holder = viewModel(key = VISIBLE_SCENES_KEY_PREFIX + viewModelClass.qualifiedName) {
        VisibleScenesHolder(
            VisibleScenes(
                visibleAction = { screenViewModel.dispatchVisible() },
                hiddenConsumer = { reason -> screenViewModel.dispatchHidden(reason) },
            ),
        )
    }
    return holder.scenes
}

// Подключение — эффектом до VisibilityEffect: эффекты применяются по порядку, onCreate раньше onVisible.
@OptIn(StrataScreenHostApi::class)
@Composable
private fun <ACTIONS : ViewActions, ROUTER : Router<*, ACTIONS>> rememberConnectedRouter(
    screenViewModel: StrataViewModel<*, *, ACTIONS, ROUTER>,
    routerFunction: (Navigator, StrataScreenLogger) -> ROUTER,
): ROUTER {
    val logger = LocalStrataScreenLogger.current
    val navigator = LocalNavigator.current
    val router = remember(navigator, logger) { routerFunction(navigator, logger) }
    DisposableEffect(screenViewModel, router) {
        screenViewModel.connect(router, logger)
        onDispose {
            // Router не отключается: News до следующего подключения уходят в Navigator записи.
        }
    }
    return router
}
