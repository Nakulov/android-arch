package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление экрана говорит, какой маршрут его открывает и из чего он состоит. Создаётся функцией [createScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии; `Unit` — данных нет
 * @param V View экрана
 * @param VM ViewModel экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property paramsFunction строит данные экрана по маршруту
 */
public class ScreenDeclaration<
    R : Route,
    P : Any,
    V : StrataView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R) -> P,
)
