package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import io.github.nakulov.strata.navigation.holder.NavigationHolder

// Действия пользователя с sheet: открыть и закрыть. Sheet — последний корень: у него своё окно.
@OptIn(ExperimentalTestApi::class)
internal class SheetGestures(
    private val backInput: SheetBackInput,
) {

    fun open(test: ComposeUiTest, holder: NavigationHolder) {
        test.setContent { SheetTestHost(holder, backInput) }
        test.onNodeWithText(HOME_LABEL).performClick()
        test.onNodeWithText(UNDER_LABEL).performClick()
        test.waitForIdle()
    }

    // Касание мимо без доводки анимации: sheet остаётся на полпути вниз.
    fun startClickOutside(test: ComposeUiTest) {
        test.mainClock.autoAdvance = false
        clickOutside(test)
        test.mainClock.advanceTimeBy(SHEET_HALF_HIDE_MILLIS)
    }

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

    fun expand(test: ComposeUiTest) {
        test.onNodeWithText(SHEET_LABEL)
            .performTouchInput { swipeUp(startY = top, endY = top - SHEET_SWIPE_DISTANCE) }
    }
}
