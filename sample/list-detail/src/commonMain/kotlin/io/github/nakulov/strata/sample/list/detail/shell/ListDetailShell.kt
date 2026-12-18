package io.github.nakulov.strata.sample.list.detail.shell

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
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute

private const val TAB_PADDING = 16
private const val TAB_MARK = "Вкладка: "
private val PANEL_COLOR = Color.LightGray
private val ACTIVE_TAB_COLOR = Color.White

// Панель вкладок видна, пока виден список: на узком окне открытая деталь занимает всё окно, и панель уезжает с ним.
@Composable
internal fun ListDetailShell(scope: ContainerScope) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(weight = 1f)) {
            scope.Content()
        }
        if (scope.activeTab in scope.shownRoutes) {
            TabsPanel(scope)
        }
    }
}

@Composable
private fun TabsPanel(scope: ContainerScope) {
    val navigator = LocalNavigator.current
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

private fun getTabTitle(tab: Route): String {
    return if (tab is ListDetailRoute.Items) TAB_MARK + tab.title else ""
}
