package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

const val SAVING_ITEM_ID = 7L
const val OUTER_HANDLE_ZERO = "Внешний · SavedStateHandle: 0"
const val OUTER_HANDLE_ONE = "Внешний · SavedStateHandle: 1"
const val INNER_HANDLE_ZERO = "Внутренний · SavedStateHandle: 0"
const val INNER_HANDLE_ONE = "Внутренний · SavedStateHandle: 1"
const val INNER_HANDLE_TWO = "Внутренний · SavedStateHandle: 2"

private const val OUTER_LABEL = "Внешний"
private const val INNER_LABEL = "Внутренний"
private const val HOME_TEXT = "Главный"
private const val FEED_TEXT = "Лента"
private const val PROFILE_TEXT = "Профиль"
private const val ITEM_TEXT = "Элемент"

// Внешний контейнер — вкладки ленты и профиля, внутренний — мастер с одним шагом; главный экран — вне контейнеров.
fun makeSavingScreens(): Screens {
    return Screens(
        setOf(
            makeOuterContainer(),
            makeInnerContainer(),
            screen<TestRoute.Home> { _ -> BasicText(text = HOME_TEXT) },
            screen<TestRoute.Feed> { _ -> BasicText(text = FEED_TEXT) },
            screen<TestRoute.Profile> { _ -> BasicText(text = PROFILE_TEXT) },
            screen<TestRoute.Item> { _ -> BasicText(text = ITEM_TEXT) },
        ),
    )
}

@OptIn(StrataNavigationTestApi::class)
fun makeTabsHolder(logger: StrataNavigationLogger): NavigationHolder {
    return createDetachedNavigationHolder(makeSavingScreens(), TestRoute.Tabs, logger)
}

@OptIn(StrataNavigationTestApi::class)
fun makeHomeHolder(logger: StrataNavigationLogger): NavigationHolder {
    return createDetachedNavigationHolder(makeSavingScreens(), TestRoute.Home, logger)
}

fun makeOpenInnerCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Flow(itemId = SAVING_ITEM_ID))
}

fun makeOpenInnerInTabCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = makeOpenInnerCommand())
}

fun makeSelectFeedCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.SelectStack(stack = TestRoute.Feed)
}

fun makeSelectProfileCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.SelectStack(stack = TestRoute.Profile)
}

private fun makeOuterContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) }) { _, scope ->
        CountTestShell(OUTER_LABEL, scope)
    }
}

private fun makeInnerContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow>(
        tabsFunction = { route ->
            listOf(TestRoute.Item(id = route.itemId))
        },
    ) { _, scope -> CountTestShell(INNER_LABEL, scope) }
}
