package io.github.nakulov.strata.screen.host

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.navigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.log.createPlatformLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс Activity: создаёт навигацию, ViewModel, Router и View и связывает их.
 *
 * ### Когда
 * У Activity есть своя логика поверх экранов: вход в аккаунт, общая ошибка. Для отдельного экрана есть `StrataScreen`.
 *
 * ### Как работает
 * Всё связано до первой отрисовки, поэтому News работают сразу. Стек экранов View рисует сама через `StrataNavHost`.
 * Router отправляет команды в корневой стек.
 *
 * ### Пример
 * ```
 * class MainActivity :
 *     StrataActivity<MainViewState, NoEvents, MainActions, MainRouter, MainViewModel>(MainViewModel::class) {
 *
 *     override val screens: Screens = createAppScreens()
 *     override val startRoute: Route = SearchRoute
 *
 *     override fun createViewModel(): MainViewModel = MainViewModel(createSessionFeature())
 *     override fun createRouter(
 *         holder: NavigationHolder,
 *         closer: ActivityCloser,
 *         logger: StrataScreenLogger,
 *     ): MainRouter = MainRouter(holder, logger)
 *     override fun createView(holder: NavigationHolder): MainView = MainView(holder)
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия Activity
 * @param ROUTER Router Activity
 * @param VM ViewModel Activity
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 */
public abstract class StrataActivity<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    private val viewModelClass: KClass<VM>,
) : ComponentActivity() {

    /**
     * Лог Activity и всех экранов её стека. По умолчанию — `Log.w` с тегом `Strata`.
     */
    protected open val screenLogger: StrataScreenLogger = createPlatformLogger()

    /**
     * Экраны, которые можно открыть в этой Activity.
     */
    protected abstract val screens: Screens

    /**
     * Маршрут первого экрана. Не используется, если стек восстановлен после поворота или убийства процесса.
     */
    protected abstract val startRoute: Route

    /**
     * Действия Activity для кода вне View, например для колбэка Activity Result API. Доступны после `onCreate`.
     */
    protected val actions: ACTIONS
        get() = viewModel.actions

    private lateinit var viewModel: VM

    /**
     * Создаёт ViewModel вместе с фичами. Поворот её не пересоздаёт.
     *
     * @return новая ViewModel
     */
    protected abstract fun createViewModel(): VM

    /**
     * Создаёт Router. Вызывается в каждом `onCreate`, в том числе после поворота.
     *
     * @param holder навигация Activity: команды идут в корневой стек
     * @param closer закрывает эту Activity
     * @param logger лог из [screenLogger]
     * @return новый Router
     */
    protected abstract fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER

    /**
     * Создаёт View. Вызывается в каждом `onCreate`, в том числе после поворота.
     *
     * @param holder навигация Activity; View передаёт её в `StrataNavHost`, чтобы нарисовать стек
     * @return новая View
     */
    protected abstract fun createView(holder: NavigationHolder): StrataView<STATE, EVENT, ACTIONS>

    // Закрыт: свой setContent без связки дал бы пустой экран без падения; настройка наследника — onActivityCreated.
    final override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val holder = navigationHolder(
            this,
            screens,
            startRoute,
        )
        viewModel = createActivityViewModel()
        val router = createRouter(
            holder,
            ActivityCloser(this),
            screenLogger,
        )
        val view = createView(holder)
        ActivityConnection(ComponentActivityPort(this)).connect(
            viewModel = viewModel,
            router = router,
            logger = screenLogger,
            createdAction = {
                showContent(view)
                onActivityCreated(savedInstanceState)
            },
        )
    }

    /**
     * Вызывается в конце `onCreate`, когда всё связано и показано. Место для своей настройки, например
     * `enableEdgeToEdge()`: сам `onCreate` переопределить нельзя.
     *
     * @param savedInstanceState сохранённое состояние Activity; `null` — Activity создана впервые
     */
    protected open fun onActivityCreated(savedInstanceState: Bundle?) {
        // Activity без своей настройки делать нечего.
    }

    private fun createActivityViewModel(): VM {
        val factory = viewModelFactory { addInitializer(viewModelClass) { createViewModel() } }
        return ViewModelProvider.create(this, factory)
            .get(viewModelClass)
    }

    @OptIn(StrataScreenHostApi::class)
    private fun showContent(view: StrataView<STATE, EVENT, ACTIONS>) {
        setContent {
            CompositionLocalProvider(LocalStrataScreenLogger provides screenLogger) {
                view.Render(
                    viewState = viewModel.viewState,
                    events = viewModel.events,
                    actions = viewModel.actions,
                )
            }
        }
    }
}
