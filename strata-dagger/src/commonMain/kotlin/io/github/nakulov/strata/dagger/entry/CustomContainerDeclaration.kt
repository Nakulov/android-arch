package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявление контейнера со своим классом говорит, какой маршрут его открывает, какие в нём стеки и какой класс его
 * показывает. Создаётся функцией [createCustomContainerEntry].
 *
 * @param R маршрут контейнера
 * @param P данные, которые контейнер получает при открытии; `Unit` — данных нет
 * @param S стеки контейнера
 * @param C класс контейнера
 * @property stackBack куда ведёт «назад» с первого экрана не первого стека
 * @property transitions переход контейнера; `null` — переход хоста
 * @property paramsFunction строит данные контейнера по маршруту
 */
public class CustomContainerDeclaration<
    R : Route,
    P : Any,
    S : ContainerStacks<R>,
    C : InjectedContainerScreen<*, *, *, *, *>,
    > internal constructor(
    public val stackBack: StackBack,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R) -> P,
)
