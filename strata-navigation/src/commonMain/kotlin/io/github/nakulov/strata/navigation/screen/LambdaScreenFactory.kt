package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

// @PublishedApi — её создаёт inline-сборщик screen<R> { … } в коде приложения. Хранилище контейнера — из хоста:
// публичный Content(route) его не принимает.
@PublishedApi
internal class LambdaScreenFactory<R : Route>(
    routeClass: KClass<R>,
    routeSerializer: KSerializer<R>,
    presentation: Presentation,
    resultType: ResultType<*>?,
    transitions: StrataTransitions?,
    private val contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
) : ScreenFactory<R>(
    routeClass = routeClass,
    routeSerializer = routeSerializer,
    presentation = presentation,
    resultType = resultType,
    transitions = transitions,
) {

    @Composable
    override fun Content(route: R) {
        contentConsumer(route, LocalParentStoreOwner.current)
    }
}
