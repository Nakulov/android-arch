package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

// Оформляет один чайник с самовывозом в открытом окне магазина.
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.orderKettle() {
    onNodeWithText(KETTLE_TEXT).performClick()
    waitForIdle()
    onNodeWithText(ORDER_TEXT).performClick()
    waitForIdle()
    onNodeWithText(NEXT_TEXT).performClick()
    waitForIdle()
    onNodeWithText(FINISH_TEXT).performClick()
    waitForIdle()
}
