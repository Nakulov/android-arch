package io.github.nakulov.strata.screen.news

import io.github.nakulov.strata.screen.log.StrataScreenLogger

/**
 * Router экрана, который никуда не переходит; подходит к любым действиям экрана. `NavigationNews` от фичи — ошибка,
 * результат экрана сверху — предупреждение в лог. Экран ждёт результат — нужен свой `Router<NoNavigation, …>`
 * с `onResult`.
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
