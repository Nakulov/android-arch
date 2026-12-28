package io.github.nakulov.strata.navigation.screen

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

// @PublishedApi — её создаёт inline-построитель activity<R>(intentFunction) в коде приложения. Запись ничего не
// рисует: запускает Activity один раз, закрытая Activity снимает запись без результата. Запуск — через Activity Result
// API: только так Strata узнаёт, что Activity закрыта.
@PublishedApi
internal class PlainActivityScreenFactory<R : Route>(
    routeClass: KClass<R>,
    routeSerializer: KSerializer<R>,
    private val intentFunction: (Context, R) -> Intent,
) : ScreenFactory<R>(
    routeClass = routeClass,
    routeSerializer = routeSerializer,
    presentation = OutsidePresentation(),
) {

    @Composable
    override fun Content(route: R) {
        val context = LocalContext.current
        val closeConsumer = LocalEntryCloseConsumer.current
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
            closeConsumer(/* result = */ null)
        }
        OutsideLaunchEffect { launcher.launch(intentFunction(context, route)) }
    }
}
