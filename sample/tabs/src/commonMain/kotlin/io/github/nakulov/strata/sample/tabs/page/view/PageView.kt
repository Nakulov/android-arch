package io.github.nakulov.strata.sample.tabs.page.view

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
import io.github.nakulov.strata.sample.tabs.page.view.model.PageViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val DEPTH_SEPARATOR = " · глубина "
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val DEEPER = "Глубже"
private const val OPEN_NOTE = "Заметка"

// Страница вкладки: «Глубже» кладёт страницу в стек вкладки, «Заметка» открывает диалог поверх оболочки.
internal class PageView : StrataView<PageViewState, NoEvents, PageActions>() {

    @Composable
    override fun Content(state: PageViewState, actions: PageActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = state.title + DEPTH_SEPARATOR + state.depth)
            BasicText(text = COUNT_PREFIX + state.count)
            BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
            BasicText(text = DEEPER, modifier = Modifier.clickable { actions.openDeeper() })
            BasicText(text = OPEN_NOTE, modifier = Modifier.clickable { actions.openNote() })
        }
    }
}
