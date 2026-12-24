package io.github.nakulov.strata.sample.dagger.launch.main.view

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.screen.view.StackSlot

const val STACK_TEXT = "стек экранов"

// Своя реализация, а не мок: composable-функцию мок не рисует (TEST-1).
fun makeStackSlot(): StackSlot {
    return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
}
