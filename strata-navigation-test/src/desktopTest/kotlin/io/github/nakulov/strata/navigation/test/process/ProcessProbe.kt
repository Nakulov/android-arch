package io.github.nakulov.strata.navigation.test.process

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

// Исключение KT-TEST-6: три счётчика с разным сроком жизни — по ним видно, что процесс потерял, а что сохранил.
@Composable
fun ProcessProbe() {
    var saveableCount by rememberSaveable { mutableStateOf(value = 0) }
    var rememberedCount by remember { mutableStateOf(value = 0) }
    var viewModelCount by viewModel { ProbeViewModel() }.count
    Column {
        BasicText(text = "rememberSaveable: $saveableCount")
        BasicText(text = "remember: $rememberedCount")
        BasicText(text = "ViewModel: $viewModelCount")
        BasicText(
            text = INCREMENT_TEXT,
            modifier = Modifier.clickable {
                saveableCount++
                rememberedCount++
                viewModelCount++
            },
        )
    }
}
