package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.ui.graphics.Color
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val HOME_LABEL = "Главный"
const val UNDER_LABEL = "Под sheet"
const val SHEET_LABEL = "Sheet"
const val DIALOG_LABEL = "Диалог"
const val UPPER_LABEL = "Верхний sheet"
const val SHEET_HANDLE = "Полоска"
const val SHEET_NEW_HANDLE = "Новая полоска"
const val SHEET_RESULT_SEPARATOR = ": "
const val UNDER_NO_RESULT = "Под sheet: null"
const val UNDER_RESULT = "Под sheet: SheetTestResult(id=7)"
const val SHEET_RESULT_ID = 7L
const val SHEET_SWIPE_DISTANCE = 600f
const val SHEET_HALF_HIDE_MILLIS = 64L
const val SHEET_LOW_HEIGHT = 200
const val SHEET_TEST_MAX_WIDTH = 300

// Пиксель sheet без текста и полоски: виден только фон.
const val SHEET_EMPTY_PIXEL = 150

fun makeSheetColor(): Color {
    return Color.Red
}

// Выше половины окна теста: у sheet есть промежуточная высота.
const val SHEET_TALL_HEIGHT = 700

// Главный открывает экран под sheet, тот — sheet, sheet закрывается с результатом.
fun makeSheetScreens(presentation: BottomSheetPresentation, sheetHeight: Int = SHEET_LOW_HEIGHT): Screens {
    return Screens(
        setOf(
            screen<SheetTestRoute.Home> { _ ->
                SheetTestScreen(label = HOME_LABEL, command = NavigationCommand.Push(route = SheetTestRoute.Under))
            },
            screen<SheetTestRoute.Under> { _ ->
                SheetTestScreen(label = UNDER_LABEL, command = NavigationCommand.Push(route = SheetTestRoute.Sheet))
            },
            screen<SheetTestRoute.Sheet, SheetTestResult>(presentation = presentation) { _ ->
                SheetTestScreen(
                    label = SHEET_LABEL,
                    command = NavigationCommand.Pop(result = SheetTestResult(id = SHEET_RESULT_ID)),
                    height = sheetHeight,
                )
            },
            screen<SheetTestRoute.Dialog>(presentation = DialogPresentation()) { _ ->
                SheetTestScreen(label = DIALOG_LABEL, command = NavigationCommand.Pop())
            },
            screen<SheetTestRoute.UpperSheet>(presentation = presentation) { _ ->
                SheetTestScreen(label = UPPER_LABEL, command = NavigationCommand.Pop())
            },
        ),
    )
}
