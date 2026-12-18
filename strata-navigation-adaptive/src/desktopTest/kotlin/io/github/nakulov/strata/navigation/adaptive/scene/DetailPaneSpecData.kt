package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

const val FIRST_LETTER_ID = 1
const val SECOND_LETTER_ID = 2
const val THIRD_LETTER_ID = 3
const val FIRST_LETTER = "Письмо 1"
const val SECOND_LETTER = "Письмо 2"
const val THIRD_LETTER = "Письмо 3"
const val SHOWN_SECOND_LETTER = "Видны: [Mail, Letter(id=2)]"
const val SHOWN_FIRST_LETTER = "Видны: [Mail, Letter(id=1)]"
const val SHOWN_MAIL = "Видны: [Mail]"
const val HALF_SWIPE = 0.5f

// Экраны со своей ViewModel; оболочка вкладок подписана видимыми маршрутами.
internal fun makeTrackedScreens(events: PaneEvents): Screens {
    return Screens(
        setOf(
            container<PaneTestRoute.Tabs>(tabsFunction = { _ -> listOf(PaneTestRoute.Mail) }) { _, scope ->
                Column {
                    BasicText(text = "Видны: ${scope.shownRoutes}")
                    scope.Content()
                }
            },
            screen<PaneTestRoute.Mail>(
                presentation = ListPanePresentation { BasicText(text = MAIL_PLACEHOLDER) },
            ) { _ ->
                viewModel { PaneTestViewModel(MAIL, events) }
                BasicText(text = MAIL)
            },
            screen<PaneTestRoute.Letter>(presentation = DetailPanePresentation) { route ->
                val label = makeLetterLabel(route.id)
                viewModel { PaneTestViewModel(label, events) }
                BasicText(text = label)
            },
        ),
    )
}

private fun makeLetterLabel(id: Int): String {
    return when (id) {
        FIRST_LETTER_ID -> FIRST_LETTER
        SECOND_LETTER_ID -> SECOND_LETTER
        THIRD_LETTER_ID -> THIRD_LETTER
        else -> throw IllegalArgumentException(/* message = */ "Нет письма с таким id")
    }
}

internal fun makePushLetter(id: Int): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = NavigationCommand.Push(route = PaneTestRoute.Letter(id)))
}

internal fun makeReplaceLetter(id: Int): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = NavigationCommand.Replace(route = PaneTestRoute.Letter(id)))
}
