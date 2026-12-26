package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс экрана контейнера: создаёт и связывает ViewModel, Router и View оболочки.
 *
 * ### Когда
 * Экран показывает внутри себя другие экраны: вкладки с панелью, список разделов или мастер. Для экрана без вложенных
 * есть [StrataScreen].
 *
 * ### Как работает
 * ViewModel живёт, пока контейнер есть в стеке, и создаётся раньше вложенного экрана. Стеки и показанный экран View
 * получает в [ContainerScope] при каждой перерисовке. При регистрации экран создают в `remember`, иначе при
 * перерисовке родителя View потеряет своё состояние.
 *
 * ### Пример
 * ```
 * class HomeScreen : StrataContainerScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(
 *     viewModelClass = HomeViewModel::class,
 * ) {
 *
 *     override val view: StrataContainerView<HomeViewState, NoEvents, HomeActions> = HomeView()
 *     override fun createViewModel(): HomeViewModel = HomeViewModel(HomeFeature())
 *     override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): HomeRouter {
 *         return HomeRouter(navigator, logger)
 *     }
 * }
 *
 * container<HomeRoute>(stacksFunction = { _ -> listOf(SearchRoute, FavoritesRoute) }) { _, scope ->
 *     remember { HomeScreen() }.Content(scope)
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 */
public abstract class StrataContainerScreen<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    private val viewModelClass: KClass<VM>,
) {

    /**
     * View оболочки. Одна на всю жизнь объекта экрана.
     */
    public abstract val view: StrataContainerView<STATE, EVENT, ACTIONS>

    /**
     * Создаёт ViewModel вместе с фичами. Вызывается один раз, пока контейнер есть в стеке. Поворот её не пересоздаёт.
     *
     * @return новая ViewModel
     */
    public abstract fun createViewModel(): VM

    /**
     * Создаёт Router. Вызывается заново после поворота и каждый раз, когда контейнер снова появляется в композиции.
     *
     * @param navigator навигация записи контейнера: стек переключает `SelectStack`, шаг открывает `OnChild`
     * @param logger лог экрана из `LocalStrataScreenLogger`
     * @return новый Router
     */
    public abstract fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER

    /**
     * Рисует оболочку с вложенным экраном. Вызывается там, где контейнер зарегистрирован, внутри `StrataNavHost`.
     *
     * @param scope область контейнера, которую передал `container`
     */
    @OptIn(StrataScreenHostApi::class)
    @Composable
    public fun Content(scope: ContainerScope) {
        val screenViewModel = rememberConnectedViewModel(
            viewModelClass = viewModelClass,
            viewModelSupplier = { createViewModel() },
            routerFunction = { navigator, logger -> createRouter(navigator, logger) },
        )
        view.Render(
            scope = scope,
            viewState = screenViewModel.viewState,
            events = screenViewModel.events,
            actions = screenViewModel.actions,
        )
    }
}
