package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

private const val INVALID_STACKS = "Стеки контейнера пусты или повторяются: "

// @PublishedApi — её создаёт inline-сборщик container<R> { … } в коде приложения. Пустой список уронил бы выбор
// стартового стека, повторы — выбор стека по маршруту: ошибка — сразу с именем маршрута.
@PublishedApi
internal class LambdaContainerFactory<R : Route>(
    routeClass: KClass<R>,
    routeSerializer: KSerializer<R>,
    resultType: ResultType<*>?,
    transitions: StrataTransitions?,
    override val stackBack: StackBack,
    private val stacksFunction: (R) -> List<Route>,
    private val contentConsumer: @Composable (R, ContainerScope) -> Unit,
) : ScreenFactory<R>(
    routeClass = routeClass,
    routeSerializer = routeSerializer,
    resultType = resultType,
    transitions = transitions,
) {

    override fun findStacks(route: R): List<Route> {
        val stacks = stacksFunction(route)
        require(stacks.isNotEmpty() && stacks.distinct() == stacks) { INVALID_STACKS + routeClass.simpleName }
        return stacks
    }

    @Composable
    override fun Content(route: R) {
        contentConsumer(route, LocalContainerScope.current)
    }
}
