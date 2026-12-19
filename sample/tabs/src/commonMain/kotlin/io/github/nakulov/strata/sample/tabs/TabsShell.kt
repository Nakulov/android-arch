package io.github.nakulov.strata.sample.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.tabs.page.router.PageRoute

private const val TAB_PADDING = 16
private val PANEL_COLOR = Color.LightGray
private val ACTIVE_TAB_COLOR = Color.White

// Оболочка без логики — простой composable: вкладки и активная — из дерева (scope), выбор вкладки — Navigator
// записи-контейнера; повторный тап по активной снимает её стек. Панель помечена containerPanel — стоит на месте.
@Composable
internal fun TabsShell(scope: ContainerScope) {
    val navigator = LocalNavigator.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(weight = 1f)) {
            scope.Content()
        }
        Row(
            modifier = Modifier.containerPanel(scope)
                .fillMaxWidth()
                .background(PANEL_COLOR),
        ) {
            scope.tabs
                .forEach { tab ->
                    val tabColor = if (tab == scope.activeTab) ACTIVE_TAB_COLOR else PANEL_COLOR
                    BasicText(
                        text = getTabTitle(tab),
                        modifier = Modifier.background(tabColor)
                            .clickable { navigator.execute(NavigationCommand.SelectTab(tab = tab)) }
                            .padding(all = TAB_PADDING.dp),
                    )
                }
        }
    }
}

private fun getTabTitle(tab: Route): String {
    return if (tab is PageRoute) tab.title else ""
}
