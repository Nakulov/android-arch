package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление экрана, который берёт данные у ViewModel своего контейнера. Создаётся функцией [createNestedScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии
 * @param CVM ViewModel контейнера
 * @param V View экрана
 * @param VM ViewModel экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 */
public class NestedScreenDeclaration<
    R : Route,
    P : Any,
    CVM : StrataViewModel<*, *, *, *>,
    V : StrataView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R, CVM) -> P,
)
