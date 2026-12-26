package io.github.nakulov.strata.dagger.container

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Собирает контейнер без своего класса из частей, которые создал Dagger. Все типы, кроме частей, выводит компилятор.
 *
 * ### Пример
 * ```
 * createPlainContainerScreen(HomeViewModel::class, component.parts()).Content(scope)
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия контейнера
 * @param ROUTER Router контейнера
 * @param VM ViewModel контейнера
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 * @param parts части контейнера из Dagger
 * @return новый контейнер
 */
@StrataDaggerGeneratedApi
public fun <
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    > createPlainContainerScreen(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataContainerView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
): StrataContainerScreen<STATE, EVENT, ACTIONS, ROUTER, VM> {
    // Своих отличий у контейнера нет: InjectedContainerScreen абстрактный, потому что от него наследуют контейнеры со
    // своим кодом.
    return object : InjectedContainerScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass, parts) {}
}
