package io.github.nakulov.strata.sample.wizard.step

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.shell.viewmodel.WizardViewModel
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
import io.github.nakulov.strata.screen.viewmodel.requireViewModel

private const val STEP_PADDING = 16
private const val MARKS_SEPARATOR = " · отметок: "
private const val MARK_SUFFIX = " · отметить"
private const val NEXT_SUFFIX = " · далее"
private const val FINISH_SUFFIX = " · готово"

// Шаг мастера: общую фичу берёт у ViewModel оболочки из parent как FeatureHandle, своей ViewModel нет.
// next — шаг после этого; null — шаг последний и завершает мастер.
// Тексты — с заголовком шага: шаг под диалогом остаётся на экране.
@Composable
internal fun WizardStep(
    title: String,
    next: WizardStepRoute?,
    parent: ViewModelStoreOwner,
) {
    val handle = remember(parent) {
        parent.requireViewModel<WizardViewModel>()
            .handle
    }
    val state by handle.state
        .collectAsStateWithLifecycle()
    val nextSuffix = if (next == null) FINISH_SUFFIX else NEXT_SUFFIX
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = STEP_PADDING.dp),
    ) {
        BasicText(text = title)
        BasicText(text = title + MARKS_SEPARATOR + state.marks)
        BasicText(text = title + MARK_SUFFIX, modifier = Modifier.clickable { handle.accept(WizardAction.Mark) })
        BasicText(text = title + nextSuffix, modifier = Modifier.clickable { goNext(handle, next) })
    }
}

private fun goNext(handle: FeatureHandle<WizardAction, WizardState>, next: WizardStepRoute?) {
    if (next == null) {
        handle.accept(WizardAction.Finish)
    } else {
        handle.accept(WizardAction.Open(step = next))
    }
}
