package io.github.nakulov.strata.sample.list.detail.settings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.list.detail.settings.view.model.ItemSettingsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val CLOSE = "Назад к элементу"

internal class ItemSettingsView : StrataView<ItemSettingsViewState, NoEvents, ItemSettingsActions>() {

    @Composable
    override fun Content(state: ItemSettingsViewState, actions: ItemSettingsActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = state.title)
            BasicText(text = CLOSE, modifier = Modifier.clickable { actions.close() })
        }
    }
}
