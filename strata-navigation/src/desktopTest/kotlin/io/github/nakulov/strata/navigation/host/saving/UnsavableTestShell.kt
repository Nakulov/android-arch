package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import io.github.nakulov.strata.navigation.screen.ContainerScope

// Исключение KT-TEST-6: оболочка теста сохранения. Кладёт в rememberSaveable значение, которое платформа не сохранит.
@Composable
fun UnsavableTestShell(scope: ContainerScope) {
    rememberSaveable { UnsavableValue() }
    scope.Content()
}
