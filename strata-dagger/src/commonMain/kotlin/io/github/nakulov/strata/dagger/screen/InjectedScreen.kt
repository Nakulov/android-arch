package io.github.nakulov.strata.dagger.screen

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс экрана, части которого создаёт Dagger.
 *
 * ### Когда
 * У экрана есть свой код или общий с другими экранами базовый класс. Экрану без своего кода класс не нужен.
 *
 * ### Как работает
 * Объект экрана создаётся заново при каждом появлении экрана, в том числе после поворота. Поэтому состояние в его
 * полях не хранят, а код в `init` может сработать несколько раз. View берётся из [ScreenParts] сразу. ViewModel и
 * Router создаются, когда их просит [StrataScreen]. ViewModel создаётся один раз, пока экран есть в стеке. Router
 * создаётся при каждом появлении экрана.
 *
 * Наследовать можно через свои базовые классы. `@Inject` нужен только последнему наследнику.
 *
 * ### Пример
 * ```
 * class SearchScreen
 * @Inject constructor(
 *     parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
 *     analytics: Analytics,
 * ) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
 *     viewModelClass = SearchViewModel::class,
 *     parts = parts,
 * ) {
 *
 *     init {
 *         analytics.onScreenShown(name = "search")
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 * @param parts части экрана из Dagger
 */
// Подавление согласовано в плане: класс абстрактный намеренно — это база для экранов со своим кодом, а готовый экран
// даёт plainScreen.
@Suppress("AbstractClassCanBeConcreteClass")
@OptIn(StrataDaggerGeneratedApi::class)
public abstract class InjectedScreen<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    private val parts: ScreenParts<out StrataView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
) : StrataScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass) {

    final override val view: StrataView<STATE, EVENT, ACTIONS> = parts.view

    final override fun createViewModel(): VM {
        return parts.viewModels
            .get()
    }

    final override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER {
        return parts.routers
            .create(navigator, logger)
    }
}
