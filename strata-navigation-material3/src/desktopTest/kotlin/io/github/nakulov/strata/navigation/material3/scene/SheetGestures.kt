package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown

// Способы, которыми пользователь закрывает sheet. Sheet — последний корень: у него своё окно.
@OptIn(ExperimentalTestApi::class)
internal class SheetGestures(
    private val backInput: SheetBackInput,
) {

    fun back(test: ComposeUiTest) {
        test.runOnIdle { backInput.back() }
    }

    fun clickOutside(test: ComposeUiTest) {
        test.onAllNodes(isRoot())
            .onLast()
            .performTouchInput { click(position = Offset(x = centerX, y = 1f)) }
    }

    fun swipe(test: ComposeUiTest) {
        test.onNodeWithText(SHEET_LABEL)
            .performTouchInput { swipeDown(startY = top, endY = top + SHEET_SWIPE_DISTANCE) }
    }
}
