package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет экран внутри контейнера, который берёт данные у ViewModel этого контейнера.
 *
 * ### Когда
 * Шаги мастера или вкладки работают с общей фичей контейнера. Экрану, которому от контейнера ничего не нужно, хватает
 * [createScreenEntry].
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Контейнер — ближайший, в
 * котором открыт экран. Его ViewModel к этому времени уже создана, и живёт она дольше экрана. Открыть такой экран в
 * другом контейнере или вне контейнера — ошибка [IllegalStateException].
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val categoryEntry =
 *     createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryView, CategoryViewModel>(
 *         paramsFunction = { _, filter -> CategoryParams(filter.handle) },
 *     )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param CVM ViewModel контейнера
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param V View экрана, класс с `@Inject`
 * @param VM ViewModel экрана, класс с `@Inject`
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
    V : StrataView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > createNestedScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    paramsFunction: (R, CVM) -> P,
): NestedScreenDeclaration<R, P, CVM, V, VM> {
    return NestedScreenDeclaration(
        presentation,
        transitions,
        paramsFunction,
    )
}
