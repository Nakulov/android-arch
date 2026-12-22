package io.github.nakulov.strata.screen.host

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
import io.github.nakulov.strata.navigation.holder.navigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.log.createPlatformLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StackSlot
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
 * Всё связано до первой отрисовки, поэтому News работают сразу. Стек экранов собирает база из [screens],
 * [createSceneStrategies] и [transitions]. View получает его областью [StackSlot] и решает, где он стоит.
 * Router отправляет команды в корневой стек.
 * Результат экрана, открытого командой `Push`, приходит в `onResult` Router Activity, пока Activity видна.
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
 *     override fun createView(stack: StackSlot): MainView = MainView(stack)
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
     * Анимации переходов стека Activity. По умолчанию — растворение.
     */
    protected open val transitions: StrataTransitions = StrataTransitions.default

    /**
     * Действия Activity для кода вне View. Доступны после `onCreate`.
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
     * @param stack стек экранов Activity; View вызывает `stack.Content` один раз там, где должен быть стек
     * @return новая View
     */
    protected abstract fun createView(stack: StackSlot): StrataView<STATE, EVENT, ACTIONS>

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
        val view = createView(createStackSlot(holder))
        ActivityConnection(ComponentActivityPort(this)).connect(
            viewModel = viewModel,
            router = router,
            logger = screenLogger,
            createdAction = {
                showContent(
                    view,
                    holder.createHostResultReceiver(),
                    router,
                )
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

    /**
     * Свои способы показа экранов стека по порядку проверки, например список и деталь рядом. Вызывается внутри
     * композиции стека, поэтому `remember` в нём работает.
     *
     * @return способы показа; пустой список — экраны открываются на всё окно
     */
    @Composable
    protected open fun createSceneStrategies(): List<SceneStrategy<Route>> {
        return emptyList()
    }

    private fun createActivityViewModel(): VM {
        val factory = viewModelFactory { addInitializer(viewModelClass) { createViewModel() } }
        return ViewModelProvider.create(this, factory)
            .get(viewModelClass)
    }

    private fun createStackSlot(holder: NavigationHolder): StackSlot {
        return StackSlot { modifier ->
            StrataNavHost(
                holder = holder,
                modifier = modifier,
                sceneStrategies = createSceneStrategies(),
                transitions = transitions,
            )
        }
    }

    @OptIn(StrataScreenHostApi::class)
    private fun showContent(
        view: StrataView<STATE, EVENT, ACTIONS>,
        hostReceiver: NavigationResultReceiver,
        router: ROUTER,
    ) {
        setContent {
            CompositionLocalProvider(LocalStrataScreenLogger provides screenLogger) {
                HostResultEffect(receiver = hostReceiver) { result -> router.onResult(result, viewModel.actions) }
                view.Render(
                    viewState = viewModel.viewState,
                    events = viewModel.events,
                    actions = viewModel.actions,
                )
            }
        }
    }
}
