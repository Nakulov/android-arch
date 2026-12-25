package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявление экрана со своим классом говорит, какой маршрут его открывает и какой класс его показывает. Создаётся
 * функцией [createCustomScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии; `Unit` — данных нет
 * @param S класс экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property paramsFunction строит данные экрана по маршруту
 */
public class CustomScreenDeclaration<
    R : Route,
    P : Any,
    S : InjectedScreen<*, *, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R) -> P,
)
