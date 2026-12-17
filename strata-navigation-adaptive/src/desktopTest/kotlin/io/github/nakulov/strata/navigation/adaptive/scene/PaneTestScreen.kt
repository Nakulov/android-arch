package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

// Экран теста: надпись label и поле с тегом label — введённое в него хранит запись.
@Composable
internal fun PaneTestScreen(label: String) {
    var text by rememberSaveable { mutableStateOf(value = "") }
    Column {
        BasicText(text = label)
        BasicTextField(
            value = text,
            onValueChange = { value -> text = value },
            modifier = Modifier.testTag(label),
        )
    }
}
