package io.github.nakulov.strata.sample.list.detail.shell.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.Route

private const val TAB_PADDING = 16
private val PANEL_COLOR = Color.LightGray
private val ACTIVE_TAB_COLOR = Color.White

// Вкладка без надписи не показывается: она пришла из сохранённого дерева, а в примере её больше нет.
@Composable
internal fun TabsPanel(
    tabs: List<Route>,
    activeTab: Route,
    titles: Map<Route, String>,
    tabConsumer: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .background(PANEL_COLOR),
    ) {
        tabs.forEach { tab ->
            titles[tab]?.let { title ->
                TabButton(
                    title = title,
                    isActive = tab == activeTab,
                    onClickAction = { tabConsumer(tab) },
                )
            }
        }
    }
}

@Composable
private fun TabButton(
    title: String,
    isActive: Boolean,
    onClickAction: () -> Unit,
) {
    BasicText(
        text = title,
        modifier = Modifier.background(if (isActive) ACTIVE_TAB_COLOR else PANEL_COLOR)
            .selectable(
                selected = isActive,
                role = Role.Tab,
                onClick = onClickAction,
            )
            .padding(all = TAB_PADDING.dp),
    )
}
