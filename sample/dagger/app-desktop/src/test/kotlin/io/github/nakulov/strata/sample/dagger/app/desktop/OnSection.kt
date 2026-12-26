package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable

// Раздел на нижней панели: тот же текст стоит и в заголовке самого раздела.
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.onSection(title: String): SemanticsNodeInteraction {
    return onNode(hasText(title) and isSelectable())
}
