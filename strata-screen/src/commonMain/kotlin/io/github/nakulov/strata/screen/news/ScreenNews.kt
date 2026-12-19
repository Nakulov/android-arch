package io.github.nakulov.strata.screen.news

import io.github.nakulov.strata.core.news.News

/**
 * News фичи экрана: общий тип для News всех трёх получателей.
 *
 * ### Когда
 * Фича экрана отправляет News разным получателям. Получателей три, у каждого свой тип: [NavigationNews] — Router,
 * [ViewNews] — View, [FeatureNews] — ViewModel.
 *
 * ### Как работает
 * Интерфейс `sealed`: наследовать его напрямую нельзя, только через эти три типа. Поэтому `StrataViewModel` проверяет
 * получателей при компиляции.
 *
 * ### Пример
 * ```
 * class SearchFeature(
 *     actor: SearchActor,
 * ) : Feature<SearchAction, SearchState, SearchEffect, ScreenNews>(
 *     initialState = SearchState(),
 *     actor = actor,
 *     reducer = SearchReducer,
 *     postProcessor = SearchPostProcessor,
 * )
 * ```
 */
public sealed interface ScreenNews : News
