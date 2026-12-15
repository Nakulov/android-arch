package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer
import kotlin.jvm.JvmName

/**
 * Фабрика экрана без зависимостей: `screen<Item> { route -> ItemScreen(route.id) }`. [presentation] — вид показа,
 * [result] — тип результата экрана для `Pop(result = …)`.
 */
public inline fun <reified R : Route> screen(
    presentation: Presentation = FullScreenPresentation,
    result: ResultType<*>? = null,
    noinline contentConsumer: @Composable (R) -> Unit,
): ScreenFactory<R> {
    return screen<R>(presentation, result) { route, _ -> contentConsumer(route) }
}

/**
 * Фабрика шага контейнера: `screen<EditStep> { route, parent -> EditStepScreen(route, parent) }`. [parent] —
 * хранилище ViewModel ближайшего контейнера записи, и у шага-диалога тоже: шаг мастера берёт из него ViewModel
 * оболочки. Запись не в контейнере — ошибка при обращении к [parent].
 */
public inline fun <reified R : Route> screen(
    presentation: Presentation = FullScreenPresentation,
    result: ResultType<*>? = null,
    noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
): ScreenFactory<R> {
    return LambdaScreenFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        presentation = presentation,
        resultType = result,
        contentConsumer = contentConsumer,
    )
}

// JvmName: без параметра result у screen<R> сигнатура на JVM та же — тип результата лишь параметр типа.

/**
 * Фабрика экрана с результатом: тип результата [O] — с маршрута `ResultRoute<O>`, другой тип не компилируется:
 * `screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { _ -> PickerScreen() }`. Без [O]
 * (`screen<PickerRoute>`) результат не объявлен — `Pop(result = …)` падает при выполнении.
 */
@JvmName("screenWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
    presentation: Presentation = FullScreenPresentation,
    noinline contentConsumer: @Composable (R) -> Unit,
): ScreenFactory<R> {
    return screen<R, O>(presentation) { route, _ -> contentConsumer(route) }
}

// JvmName — как у перегрузки выше.

/**
 * Шаг контейнера с результатом: `screen<EditStep, EditResult> { route, parent -> … }`, [O] — с маршрута
 * `ResultRoute<O>`; второй параметр лямбды — хранилище ViewModel ближайшего контейнера, как у `screen<R>`.
 */
@JvmName("screenWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
    presentation: Presentation = FullScreenPresentation,
    noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
): ScreenFactory<R> {
    return LambdaScreenFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        presentation = presentation,
        resultType = ResultType.of<O>(),
        contentConsumer = contentConsumer,
    )
}
