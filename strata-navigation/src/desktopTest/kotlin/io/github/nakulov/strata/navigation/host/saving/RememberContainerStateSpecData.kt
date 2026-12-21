package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.saveable.SaveableStateRegistry
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

const val NO_REGISTRY_MESSAGE =
    "Нет SaveableStateRegistry: состояние контейнера создаётся внутри SaveableStateProvider"

private const val FEED_TEXT = "Лента"

// Контейнер, оболочка которого кладёт в rememberSaveable несохраняемое значение.
@OptIn(StrataNavigationTestApi::class)
fun makeUnsavableHolder(logger: StrataNavigationLogger): NavigationHolder {
    return createDetachedNavigationHolder(
        Screens(
            setOf(
                container<TestRoute.Tabs>(
                    tabsFunction = { _ -> listOf(TestRoute.Feed) },
                ) { _, scope -> UnsavableTestShell(scope) },
                screen<TestRoute.Feed> { _ -> BasicText(text = FEED_TEXT) },
            ),
        ),
        TestRoute.Tabs,
        logger,
    )
}

// Исключение KT-TEST-6: реестр платформы, который отвергает UnsavableValue, как Android отвергает не-Bundle значения.
fun makeRejectingRegistry(): SaveableStateRegistry {
    return SaveableStateRegistry(restoredValues = null, canBeSaved = { value -> value !is UnsavableValue })
}
