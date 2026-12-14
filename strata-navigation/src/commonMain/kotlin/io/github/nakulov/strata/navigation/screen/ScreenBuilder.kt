package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer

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
