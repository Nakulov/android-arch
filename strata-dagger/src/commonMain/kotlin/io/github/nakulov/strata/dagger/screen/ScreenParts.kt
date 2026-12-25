package io.github.nakulov.strata.dagger.screen

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import javax.inject.Inject
import javax.inject.Provider

/**
 * Части экрана, которые создаёт Dagger: View, ViewModel и Router. Свой класс экрана получает их через `@Inject` и
 * передаёт в [InjectedScreen].
 *
 * ### Пример
 * ```
 * class SearchScreen
 * @Inject constructor(
 *     parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
 * ) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
 *     viewModelClass = SearchViewModel::class,
 *     parts = parts,
 * )
 * ```
 *
 * @param V View экрана
 * @param VM ViewModel экрана
 * @param ROUTER Router экрана
 * @property view View; новая у каждого объекта частей
 * @property viewModels создаёт ViewModel; экран вызывает его один раз, пока он есть в стеке
 * @property routers создаёт Router при каждом появлении экрана
 */
@OptIn(StrataDaggerGeneratedApi::class)
public class ScreenParts<V, VM, ROUTER>
@Inject
@StrataDaggerGeneratedApi
constructor(
    internal val view: V,
    internal val viewModels: Provider<VM>,
    internal val routers: RouterFactory<ROUTER>,
)
