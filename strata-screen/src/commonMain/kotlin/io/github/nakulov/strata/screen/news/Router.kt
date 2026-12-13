package io.github.nakulov.strata.screen.news

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * Навигация экрана: News фичи типа [NAV] переводит в команды `Navigator` ([onNavigation]), результат экрана сверху —
 * в действия экрана [ACTIONS] ([onResult]). Создаёт его `StrataScreen` с `Navigator` записи и логом экрана:
 * `class SearchRouter(navigator, logger) : Router<SearchNavigation, SearchActions>(SearchNavigation::class, logger)`.
 * Router не хранит Activity и `actions`: после поворота экран создаёт новый.
 */
public abstract class Router<NAV : NavigationNews, in ACTIONS>(
    private val navigationClass: KClass<NAV>,
    private val logger: StrataScreenLogger,
) {

    public abstract fun onNavigation(news: NAV)

    /**
     * Результат экрана, снятого над этим (`Pop(result = …)`): переводится в вызов [actions]. По умолчанию
     * не обработан — предупреждение в лог экрана.
     */
    public open fun onResult(result: NavigationResult, actions: ACTIONS) {
        logger.warn(message = "${this::class.simpleName}: результат не обработан — $result")
    }

    internal fun dispatch(news: NavigationNews) {
        val navigation = checkNotNull(navigationClass.safeCast(news)) {
            "${this::class.simpleName} принимает ${navigationClass.simpleName}, пришла $news"
        }
        onNavigation(navigation)
    }
}
