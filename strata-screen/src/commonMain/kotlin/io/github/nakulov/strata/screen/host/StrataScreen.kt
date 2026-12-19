package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс экрана: создаёт и связывает ViewModel, Router и View.
 *
 * ### Когда
 * Экран открывается навигацией Strata. Для контейнера с вкладками или шагами есть [StrataContainerScreen], для целой
 * Activity — `StrataActivity`.
 *
 * ### Как работает
 * ViewModel живёт, пока экран есть в стеке. Экран сообщает ей о видимости, а Router передаёт результат закрытого
 * экрана. При регистрации экран создают в `remember`, иначе при перерисовке родителя View потеряет своё состояние.
 *
 * ### Пример
 * ```
 * class SearchScreen(
 *     private val repository: SearchRepository,
 * ) : StrataScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
 *     viewModelClass = SearchViewModel::class,
 * ) {
 *
 *     override val view: StrataView<SearchViewState, SearchEvent, SearchActions> = SearchView()
 *     override fun createViewModel(): SearchViewModel = SearchViewModel(SearchFeature(SearchActor(repository)))
 *     override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SearchRouter {
 *         return SearchRouter(navigator, logger)
 *     }
 * }
 *
 * screen<SearchRoute> { _ -> remember { SearchScreen(repository) }.Content() }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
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

    /**
     * View экрана. Одна на всю жизнь объекта экрана.
     */
    public abstract val view: StrataView<STATE, EVENT, ACTIONS>

    /**
     * Создаёт ViewModel вместе с фичами. Вызывается один раз, пока экран есть в стеке. Поворот её не пересоздаёт.
     *
     * @return новая ViewModel
     */
    public abstract fun createViewModel(): VM

    /**
     * Создаёт Router. Вызывается заново после поворота и каждый раз, когда экран снова появляется в композиции.
     *
     * @param navigator навигация этого экрана
     * @param logger лог экрана из `LocalStrataScreenLogger`
     * @return новый Router
     */
    public abstract fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER

    /**
     * Рисует экран. Вызывается там, где экран зарегистрирован, внутри `StrataNavHost`.
     */
    @OptIn(StrataScreenHostApi::class)
    @Composable
    public fun Content() {
        val screenViewModel = rememberConnectedViewModel(
            viewModelClass = viewModelClass,
            viewModelSupplier = { createViewModel() },
            routerFunction = { navigator, logger -> createRouter(navigator, logger) },
        )
        view.Render(
            viewState = screenViewModel.viewState,
            events = screenViewModel.events,
            actions = screenViewModel.actions,
        )
    }
}
