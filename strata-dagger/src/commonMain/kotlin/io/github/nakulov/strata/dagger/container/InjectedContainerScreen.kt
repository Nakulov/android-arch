package io.github.nakulov.strata.dagger.container

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс контейнера, части которого создаёт Dagger.
 *
 * ### Когда
 * У контейнера есть свой код или общий с другими контейнерами базовый класс. Контейнеру без своего кода класс не нужен.
 *
 * ### Как работает
 * Объект контейнера создаётся заново при каждом появлении контейнера, в том числе после поворота. Поэтому состояние в
 * его полях не хранят, а код в `init` может сработать несколько раз. View берётся из [ScreenParts] сразу. ViewModel и
 * Router создаются, когда их просит [StrataContainerScreen]. ViewModel создаётся один раз, пока контейнер есть в стеке.
 * Router создаётся при каждом появлении контейнера.
 *
 * Наследовать можно через свои базовые классы. `@Inject` нужен только последнему наследнику.
 *
 * ### Пример
 * ```
 * class HomeScreen
 * @Inject constructor(
 *     parts: ScreenParts<HomeView, HomeViewModel, HomeRouter>,
 *     analytics: Analytics,
 * ) : InjectedContainerScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(
 *     viewModelClass = HomeViewModel::class,
 *     parts,
 * ) {
 *
 *     init {
 *         analytics.onScreenShown(name = "home")
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия контейнера
 * @param ROUTER Router контейнера
 * @param VM ViewModel контейнера
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 * @param parts части контейнера из Dagger
 */
// Подавление согласовано в плане: класс абстрактный намеренно — это база для контейнеров со своим кодом, а готовый
// контейнер даёт createPlainContainerScreen.
@Suppress("AbstractClassCanBeConcreteClass")
@OptIn(StrataDaggerGeneratedApi::class)
public abstract class InjectedContainerScreen<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    private val parts: ScreenParts<out StrataContainerView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
) : StrataContainerScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass) {

    final override val view: StrataContainerView<STATE, EVENT, ACTIONS> = parts.view

    final override fun createViewModel(): VM {
        return parts.viewModels
            .get()
    }

    final override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER {
        return parts.routers
            .create(navigator, logger)
    }
}
