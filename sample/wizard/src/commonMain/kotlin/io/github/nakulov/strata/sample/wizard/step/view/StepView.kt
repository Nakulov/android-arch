package io.github.nakulov.strata.sample.wizard.step.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val STEP_PADDING = 16
private const val MARKS_SEPARATOR = " · отметок: "
private const val MARK_SUFFIX = " · отметить"
private const val NEXT_SUFFIX = " · далее"
private const val FINISH_SUFFIX = " · готово"

// Тексты — с заголовком шага: шаг под диалогом остаётся на экране.
internal class StepView : StrataView<StepViewState, NoEvents, StepActions>() {

    @Composable
    override fun Content(state: StepViewState, actions: StepActions) {
        val nextSuffix = if (state.isLast) FINISH_SUFFIX else NEXT_SUFFIX
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = STEP_PADDING.dp),
        ) {
            BasicText(text = state.title)
            BasicText(text = state.title + MARKS_SEPARATOR + state.marks)
            BasicText(text = state.title + MARK_SUFFIX, modifier = Modifier.clickable { actions.mark() })
            BasicText(text = state.title + nextSuffix, modifier = Modifier.clickable { actions.goNext() })
        }
    }
}
