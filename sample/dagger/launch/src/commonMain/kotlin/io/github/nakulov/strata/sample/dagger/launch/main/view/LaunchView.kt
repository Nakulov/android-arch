package io.github.nakulov.strata.sample.dagger.launch.main.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

// Рисует только стек: всё содержимое — на экранах.
class LaunchView
@Inject constructor(
    private val stack: StackSlot,
) : StrataView<LaunchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: LaunchViewState, actions: NoActions) {
        stack.Content(modifier = Modifier.fillMaxSize())
    }
}
