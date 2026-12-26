package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет экран со своим классом внутри контейнера, который берёт данные у ViewModel этого контейнера.
 *
 * ### Когда
 * То же, что [createNestedScreenEntry], но у экрана есть свой код или общий с другими экранами базовый класс.
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Контейнер — ближайший, в
 * котором открыт экран. Открыть такой экран в другом контейнере или вне контейнера — ошибка [IllegalStateException].
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val categoryEntry =
 *     createCustomNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryScreen>(
 *         paramsFunction = { _, filter -> CategoryParams(filter.handle) },
 *     )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param CVM ViewModel контейнера
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param S класс экрана с `@Inject`, наследник [InjectedScreen]
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    CVM : StrataViewModel<*, *, *, *>,
    P : Any,
    S : InjectedScreen<*, *, *, *, *>,
    > createCustomNestedScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    paramsFunction: (R, CVM) -> P,
): CustomNestedScreenDeclaration<R, P, CVM, S> {
    return CustomNestedScreenDeclaration(
        presentation,
        transitions,
        paramsFunction,
    )
}
