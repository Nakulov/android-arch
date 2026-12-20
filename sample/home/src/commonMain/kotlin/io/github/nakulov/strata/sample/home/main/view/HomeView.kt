package io.github.nakulov.strata.sample.home.main.view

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
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Главный"

internal class HomeView : StrataView<HomeViewState, NoEvents, HomeActions>() {

    @Composable
    override fun Content(state: HomeViewState, actions: HomeActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            state.items
                .forEach { item ->
                    BasicText(text = item.title, modifier = Modifier.clickable { actions.openItem(item.id) })
                }
        }
    }
}
