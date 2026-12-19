package io.github.nakulov.strata.sample.windows.page.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.windows.page.view.model.PageViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val PAGE_PREFIX = "Страница "
private const val NEXT = "Дальше"

internal class PageView : StrataView<PageViewState, NoEvents, PageActions>() {

    @Composable
    override fun Content(state: PageViewState, actions: PageActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = PAGE_PREFIX + state.number)
            BasicText(text = NEXT, modifier = Modifier.clickable { actions.openNext() })
        }
    }
}
