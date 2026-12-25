package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.ContainerScope

// Оболочка контейнера для теста хоста, как RouteTestScreen — экран. Подписывает активную вкладку именем маршрута и
// по клику выполняет tabCommand Navigator-ом записи-контейнера; под подписью — экран вкладки, всё — под тегом оболочки.
@Composable
fun ContainerTestShell(
    scope: ContainerScope,
    tag: String,
    tabCommand: NavigationCommand,
    panelTag: String,
) {
    val navigator = LocalNavigator.current
    Column(modifier = Modifier.testTag(tag)) {
        BasicText(
            text = scope.activeStack
                .toString(),
            modifier = Modifier.containerPanel(scope)
                .testTag(panelTag)
                .clickable { navigator.execute(tabCommand) },
        )
        scope.Content()
    }
}
