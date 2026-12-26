package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.IntSize
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.mockk.every
import io.mockk.mockk

const val MAIL = "Почта"
const val ARCHIVE = "Архив"
const val MAIL_PLACEHOLDER = "Выберите письмо"
const val ARCHIVE_PLACEHOLDER = "Архив пуст"
const val LETTER = "Письмо 1"
const val SETTINGS = "Настройки"
const val SHEET = "Sheet"
const val TYPED = "черновик"
const val NARROW_WIDTH = 839
const val WIDE_WIDTH = 840
const val LARGE_WIDTH = 1200

// Начало перехода: растворение длится 300 мс, уходящий экран ещё был бы на месте.
const val PANE_START_MILLIS = 64L

private const val WINDOW_HEIGHT = 700

// Плотность в `runComposeUiTest` — 1: пиксели равны dp.
fun makeWindowInfo(width: Int): WindowInfo {
    return mockk<WindowInfo> {
        every { isWindowFocused } returns true
        every { containerSize } returns IntSize(width, WINDOW_HEIGHT)
    }
}

internal fun makePaneScreens(): Screens {
    return Screens(
        setOf(
            container<PaneTestRoute.Tabs>(
                stacksFunction = { _ -> listOf(PaneTestRoute.Mail, PaneTestRoute.Archive) },
            ) { _, scope -> scope.Content() },
            screen<PaneTestRoute.Mail>(
                presentation = ListPanePresentation { BasicText(text = MAIL_PLACEHOLDER) },
            ) { _ -> PaneTestScreen(MAIL) },
            screen<PaneTestRoute.Archive>(
                presentation = ListPanePresentation { BasicText(text = ARCHIVE_PLACEHOLDER) },
            ) { _ -> PaneTestScreen(ARCHIVE) },
            screen<PaneTestRoute.Letter>(presentation = DetailPanePresentation) { _ -> PaneTestScreen(LETTER) },
            screen<PaneTestRoute.Settings>(presentation = DetailPanePresentation) { _ -> PaneTestScreen(SETTINGS) },
            screen<PaneTestRoute.Sheet>(presentation = BottomSheetPresentation()) { _ -> PaneTestScreen(SHEET) },
        ),
    )
}

internal fun makeOpenLetter(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = PaneTestRoute.Letter(id = 1))
}

internal fun makeOpenLetterAndSettings(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(
        commands = listOf(makeOpenLetter(), NavigationCommand.Push(route = PaneTestRoute.Settings)),
    )
}

internal fun makeOpenLetterAndSettingsInArchive(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(
        commands = listOf(
            NavigationCommand.SelectStack(stack = PaneTestRoute.Archive),
            NavigationCommand.OnChild(command = makeOpenLetterAndSettings()),
        ),
    )
}

internal fun makeOpenSheet(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = PaneTestRoute.Sheet)
}
