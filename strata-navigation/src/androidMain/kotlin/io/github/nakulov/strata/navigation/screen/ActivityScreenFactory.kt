package io.github.nakulov.strata.navigation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

// @PublishedApi — её создаёт inline-построитель activity<R, O>(contract) в коде приложения. Запись ничего не рисует:
// запускает Activity один раз, ответ закрывает запись и уходит открывшему.
@PublishedApi
internal class ActivityScreenFactory<R : ResultRoute<O>, O : NavigationResult>(
    routeClass: KClass<R>,
    routeSerializer: KSerializer<R>,
    resultType: ResultType<O>,
    private val contract: ActivityResultContract<R, O>,
) : ScreenFactory<R>(
    routeClass = routeClass,
    routeSerializer = routeSerializer,
    presentation = OutsidePresentation(),
    resultType = resultType,
) {

    @Composable
    override fun Content(route: R) {
        val closeConsumer = LocalEntryCloseConsumer.current
        val launcher = rememberLauncherForActivityResult(contract) { result -> closeConsumer(result) }
        OutsideLaunchEffect { launcher.launch(route) }
    }
}
