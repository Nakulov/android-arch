package io.github.nakulov.strata.screen.news

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * Базовый класс навигации экрана: переводит News фич в команды навигации, а результат закрытого экрана — в действия.
 *
 * ### Когда
 * У каждого экрана на `StrataScreen` или `StrataActivity` свой Router.
 *
 * ### Как работает
 * После поворота экран создаёт новый Router. Поэтому в нём не хранят состояние, а Activity и действия экрана не
 * сохраняют в полях.
 *
 * ### Пример
 * ```
 * class SearchRouter(
 *     private val navigator: Navigator,
 *     logger: StrataScreenLogger,
 * ) : Router<SearchNavigation, SearchActions>(SearchNavigation::class, logger) {
 *
 *     override fun onNavigation(news: SearchNavigation) {
 *         when (news) {
 *             is SearchNavigation.OpenItem -> navigator.execute(Push(route = FoundItemRoute(news.id)))
 *         }
 *     }
 * }
 * ```
 *
 * @param NAV тип News для навигации
 * @param ACTIONS действия экрана
 * @param navigationClass класс [NAV]; другая [NavigationNews] — ошибка [IllegalStateException]
 * @param logger лог экрана
 */
public abstract class Router<NAV : NavigationNews, in ACTIONS>(
    private val navigationClass: KClass<NAV>,
    private val logger: StrataScreenLogger,
) {

    /**
     * Выполняет переход по News фичи.
     *
     * @param news News одной из фич экрана
     */
    public abstract fun onNavigation(news: NAV)

    /**
     * Получает результат закрытого экрана. Router экрана получает его, когда экран виден. Router Activity получает
     * результат экранов, открытых её командой `Push`, когда видна Activity. Вызывается один раз на результат.
     * Реализация по умолчанию пишет предупреждение в лог: результат никто не обработал.
     *
     * @param result результат из команды `Pop(result = …)`
     * @param actions действия экрана или Activity, в которые результат передают дальше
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
