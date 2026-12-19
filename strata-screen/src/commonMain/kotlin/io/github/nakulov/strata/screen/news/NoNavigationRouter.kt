package io.github.nakulov.strata.screen.news

import io.github.nakulov.strata.screen.log.StrataScreenLogger

/**
 * Router экрана, который никуда не переходит.
 *
 * ### Когда
 * У экрана нет переходов. Router подходит к любым действиям экрана.
 *
 * ### Как работает
 * [NavigationNews] от фичи — ошибка [IllegalStateException]. Результат экрана сверху пишет предупреждение в лог. Если
 * экран ждёт результат, ему нужен свой `Router<NoNavigation, …>` с `onResult`.
 *
 * ### Пример
 * ```
 * override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
 *     return NoNavigationRouter(logger)
 * }
 * ```
 *
 * @param logger лог экрана
 */
public class NoNavigationRouter(
    logger: StrataScreenLogger,
) : Router<NoNavigation, Any>(
    navigationClass = NoNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: NoNavigation) {
        // У NoNavigation нет значений: вызвать функцию не с чем.
    }
}
