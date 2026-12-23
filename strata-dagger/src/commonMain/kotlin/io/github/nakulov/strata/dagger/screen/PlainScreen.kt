package io.github.nakulov.strata.dagger.screen

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Собирает экран без своего класса из частей, которые создал Dagger. Все типы, кроме частей, выводит компилятор.
 *
 * ### Пример
 * ```
 * plainScreen(SearchViewModel::class, component.parts()).Content()
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 * @param parts части экрана из Dagger
 * @return новый экран
 */
@StrataDaggerGeneratedApi
public fun <
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    > plainScreen(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
): StrataScreen<STATE, EVENT, ACTIONS, ROUTER, VM> {
    // Своих отличий у экрана нет: InjectedScreen абстрактный, потому что от него наследуют экраны со своим кодом.
    return object : InjectedScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass, parts) {}
}
