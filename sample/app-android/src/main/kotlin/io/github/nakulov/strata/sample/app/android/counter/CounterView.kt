package io.github.nakulov.strata.sample.app.android.counter

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val SAVE = "Показать тост"
private const val PICK = "Выбрать в диалоге"
private const val SAVED_PREFIX = "Счёт сейчас: "

// Тост — системный вызов демо: в библиотеке такие вызовы за обёртками, демо показывает событие View как есть.
class CounterView(
    private val context: Context,
) : StrataView<CounterViewState, CounterNews.Saved, CounterActions>() {

    @Composable
    override fun Content(state: CounterViewState, actions: CounterActions) {
        val visibilityLog = state.visibilityLog
        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = COUNT_PREFIX + state.count)
            BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
            BasicText(text = SAVE, modifier = Modifier.clickable { actions.save() })
            BasicText(text = PICK, modifier = Modifier.clickable { actions.openPicker() })
            visibilityLog.forEach { entry -> BasicText(text = entry) }
        }
    }

    override suspend fun onEvent(event: CounterNews.Saved) {
        Toast.makeText(
            context,
            SAVED_PREFIX + event.count,
            Toast.LENGTH_SHORT,
        )
            .show()
    }
}
