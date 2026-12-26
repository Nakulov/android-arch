package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление экрана со своим классом, который берёт данные у ViewModel своего контейнера. Создаётся функцией
 * [createCustomNestedScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии
 * @param CVM ViewModel контейнера
 * @param S класс экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 */
public class CustomNestedScreenDeclaration<
    R : Route,
    P : Any,
    CVM : StrataViewModel<*, *, *, *>,
    S : InjectedScreen<*, *, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R, CVM) -> P,
)
