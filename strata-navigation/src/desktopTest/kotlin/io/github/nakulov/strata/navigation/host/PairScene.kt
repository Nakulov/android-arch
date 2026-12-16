package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route

// Исключение KT-TEST-6: сцена из двух записей рядом — без зависимости от adaptive. Ключ — нижняя запись пары: замена
// верхней меняет содержимое той же сцены, как деталь рядом со списком.
data class PairScene(
    override val entries: List<NavEntry<Route>>,
    override val previousEntries: List<NavEntry<Route>>,
) : Scene<Route> {

    override val key: Any = entries.first()
        .contentKey
    override val content: @Composable () -> Unit = {
        Row {
            entries.forEach { entry -> entry.Content() }
        }
    }
}
