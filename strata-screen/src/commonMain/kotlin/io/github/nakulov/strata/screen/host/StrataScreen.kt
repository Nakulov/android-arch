package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver
import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.visibility.VisibilityEffect
import kotlin.reflect.KClass

/**
 * База экрана: создаёт ViewModel в хранилище записи стека, подключает к ней хранилище состояния, Router и лог экрана,
 * сообщает ей о видимости, передаёт Router результат экрана сверху и рисует [view]. Регистрация в навигации —
 * обычная фабрика, экран — в `remember`: `screen<SearchRoute> { _ -> remember { SearchScreen(deps) }.Content() }`.
 * [viewModelClass] — ключ ViewModel в хранилище записи: `SearchViewModel::class`.
 */
public abstract class StrataScreen<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    private val viewModelClass: KClass<VM>,
) {

    public abstract val view: StrataView<STATE, EVENT, ACTIONS>

    /** ViewModel экрана с фичами; вызывается один раз за жизнь записи стека. */
    public abstract fun createViewModel(): VM

    /** Router с `Navigator` записи и логом экрана; создаётся заново в каждой композиции — после поворота тоже. */
    public abstract fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER

    /** Экран в записи стека: ViewModel, Router, видимость, результат и View. */
    @OptIn(StrataScreenHostApi::class)
    @Composable
    public fun Content() {
        val screenViewModel = rememberScreenViewModel()
        val router = rememberConnectedRouter(screenViewModel)
        var isVisible by remember { mutableStateOf(value = false) }
        VisibilityEffect(
            visibleAction = {
                screenViewModel.dispatchVisible()
                isVisible = true
            },
            hiddenConsumer = { reason ->
                isVisible = false
                screenViewModel.dispatchHidden(reason)
            },
        )
        ResultEffect(
            isVisible = isVisible,
            receiver = LocalResultReceiver.current,
            resultConsumer = { result -> router.onResult(result, screenViewModel.actions) },
        )
        view.Render(
            viewState = screenViewModel.viewState,
            events = screenViewModel.events,
            actions = screenViewModel.actions,
        )
    }

    @Composable
    private fun rememberScreenViewModel(): VM {
        val factory = remember { createViewModelFactory() }
        return viewModel(modelClass = viewModelClass, factory = factory)
    }

    private fun createViewModelFactory(): ViewModelProvider.Factory {
        return viewModelFactory { addInitializer(viewModelClass) { createViewModel() } }
    }

    // Подключение — эффектом до VisibilityEffect: эффекты применяются по порядку, onCreate раньше onVisible.
    @OptIn(StrataScreenHostApi::class)
    @Composable
    private fun rememberConnectedRouter(screenViewModel: VM): ROUTER {
        val logger = LocalStrataScreenLogger.current
        val navigator = LocalNavigator.current
        val storage = viewModel { SavedStateHolder(createSavedStateHandle()) }
        val router = remember(navigator, logger) { createRouter(navigator, logger) }
        DisposableEffect(screenViewModel, router) {
            screenViewModel.connect(
                handle = storage.handle,
                router = router,
                logger = logger,
            )
            onDispose {
                // Router не отключается: News до следующего подключения уходят в Navigator записи.
            }
        }
        return router
    }
}
