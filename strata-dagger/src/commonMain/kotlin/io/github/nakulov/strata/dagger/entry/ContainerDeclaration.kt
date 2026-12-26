package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление контейнера говорит, какой маршрут его открывает, какие в нём стеки и из чего он состоит. Создаётся
 * функцией [createContainerEntry].
 *
 * @param R маршрут контейнера
 * @param P данные, которые контейнер получает при открытии; `Unit` — данных нет
 * @param S стеки контейнера
 * @param V View контейнера
 * @param VM ViewModel контейнера
 * @property stackBack куда ведёт «назад» с первого экрана не первого стека
 * @property transitions переход контейнера; `null` — переход хоста
 * @property paramsFunction строит данные контейнера по маршруту
 */
public class ContainerDeclaration<
    R : Route,
    P : Any,
    S : ContainerStacks<R>,
    V : StrataContainerView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > internal constructor(
    public val stackBack: StackBack,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R) -> P,
)
