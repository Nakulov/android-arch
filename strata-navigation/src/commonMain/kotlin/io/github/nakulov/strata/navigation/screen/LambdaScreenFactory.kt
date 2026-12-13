package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

// @PublishedApi — её создаёт inline-сборщик screen<R> { … } в коде приложения.
@PublishedApi
internal class LambdaScreenFactory<R : Route>(
    routeClass: KClass<R>,
    routeSerializer: KSerializer<R>,
    presentation: Presentation,
    resultType: ResultType<*>?,
    private val contentConsumer: @Composable (R) -> Unit,
) : ScreenFactory<R>(
    routeClass = routeClass,
    routeSerializer = routeSerializer,
    presentation = presentation,
    resultType = resultType,
) {

    @Composable
    override fun Content(route: R) {
        contentConsumer(route)
    }
}
