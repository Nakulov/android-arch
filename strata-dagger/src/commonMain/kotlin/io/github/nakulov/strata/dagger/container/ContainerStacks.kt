package io.github.nakulov.strata.dagger.container

import io.github.nakulov.strata.navigation.Route

/**
 * Говорит, какие стеки есть у контейнера и с какого экрана начинается каждый.
 *
 * ### Когда
 * Класс нужен каждому контейнеру, который объявлен для Dagger. Первые экраны стеков обычно лежат в других модулях, и
 * их маршруты дают контракты: класс получает их через `@Inject`.
 *
 * ### Как работает
 * Dagger создаёт объект вместе с набором экранов, раньше самого контейнера. Поэтому ему доступны граф приложения и
 * общие объекты своего [стека][io.github.nakulov.strata.dagger.stack.Stack], но не данные из `paramsFunction` и не
 * модули из [io.github.nakulov.strata.dagger.entry.ScreenEntry]. Состояние в нём не хранят: у навигации и у фичи
 * объекты разные.
 *
 * ### Пример
 * ```
 * class HomeStacks
 * @Inject constructor(
 *     private val search: SearchContract,
 *     private val favorites: FavoritesContract,
 * ) : ContainerStacks<HomeRoute> {
 *
 *     override fun createStartRoutes(route: HomeRoute): List<Route> {
 *         return listOf(search.createRoute(), favorites.createRoute())
 *     }
 * }
 * ```
 *
 * @param R маршрут контейнера
 */
public interface ContainerStacks<R : Route> {

    /**
     * Возвращает маршруты первых экранов, по одному на стек. Вызывается, когда контейнер открывается. После убийства
     * процесса стеки восстанавливаются сами, без этой функции.
     *
     * @param route маршрут контейнера
     * @return маршруты без повторов, хотя бы один; первый стек — стартовый
     */
    public fun createStartRoutes(route: R): List<Route>
}
