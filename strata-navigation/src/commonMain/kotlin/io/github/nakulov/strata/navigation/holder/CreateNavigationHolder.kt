package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.UuidSupplier
import io.github.nakulov.strata.navigation.command.BackReducer
import io.github.nakulov.strata.navigation.command.CommandReducer
import io.github.nakulov.strata.navigation.command.EntryFactory
import io.github.nakulov.strata.navigation.command.PopReducer
import io.github.nakulov.strata.navigation.command.PushReducer
import io.github.nakulov.strata.navigation.command.StackReducer
import io.github.nakulov.strata.navigation.command.StackTrimmer
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.log.createPlatformLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.NavigationStateCodec

internal fun createNavigationHolder(
    screens: Screens,
    start: Route,
    savedText: String?,
    logger: StrataNavigationLogger = createPlatformLogger(),
    idSupplier: () -> String = UuidSupplier(),
): NavigationHolder {
    val entryFactory = EntryFactory(screens, idSupplier)
    val popReducer = PopReducer(screens)
    val codec = NavigationStateCodec(screens.serializersModule)
    val initialState = savedText?.let { text -> codec.decodeOrNull(text, logger) }
        ?: NavigationState(root = listOf(entryFactory.createEntry(start)))
    return NavigationHolder(
        screens = screens,
        initialState = initialState,
        commandReducer = CommandReducer(
            pushReducer = PushReducer(entryFactory, screens),
            popReducer = popReducer,
            stackReducer = StackReducer(),
            stackTrimmer = StackTrimmer(),
        ),
        backReducer = BackReducer(popReducer, screens),
        codec = codec,
        logger = logger,
    )
}

// После обновления приложения маршрута сохранённого дерева может не быть в Screens: падать при каждом запуске
// хуже, чем начать со стартового экрана.
private fun NavigationStateCodec.decodeOrNull(text: String, logger: StrataNavigationLogger): NavigationState? {
    return try {
        decode(text)
    } catch (error: IllegalArgumentException) {
        logger.warn(message = "Сохранённое дерево навигации не прочитано, начинаем со стартового экрана: $error")
        null
    }
}
