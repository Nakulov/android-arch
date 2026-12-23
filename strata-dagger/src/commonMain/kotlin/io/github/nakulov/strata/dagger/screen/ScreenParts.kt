package io.github.nakulov.strata.dagger.screen

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import javax.inject.Inject
import javax.inject.Provider

/**
 * Части экрана, которые создаёт Dagger: View, ViewModel и Router.
 *
 * ### Пример
 * ```
 * @OptIn(StrataDaggerGeneratedApi::class)
 * @Subcomponent
 * interface SearchComponent {
 *
 *     fun parts(): ScreenParts<SearchView, SearchViewModel, SearchRouter>
 * }
 *
 * plainScreen(SearchViewModel::class, component.parts()).Content()
 * ```
 *
 * @param V View экрана
 * @param VM ViewModel экрана
 * @param ROUTER Router экрана
 * @property view View; новая у каждого объекта частей
 * @property viewModels создаёт ViewModel; экран вызывает его один раз, пока он есть в стеке
 * @property routers создаёт Router при каждом появлении экрана
 */
@StrataDaggerGeneratedApi
public class ScreenParts<V, VM, ROUTER>
@Inject constructor(
    internal val view: V,
    internal val viewModels: Provider<VM>,
    internal val routers: RouterFactory<ROUTER>,
)
