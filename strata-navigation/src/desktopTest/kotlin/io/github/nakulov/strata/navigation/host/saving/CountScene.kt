package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route

// Исключение KT-TEST-6, отступление от KT-KIT-3, как у PairScene: настоящая сцена со своим rememberSaveable — как
// раскладка панелей рядом со списком. Рисуется в слоте оболочки; клик по счёту увеличивает его.
data class CountScene(
    private val entry: NavEntry<Route>,
    override val previousEntries: List<NavEntry<Route>>,
) : Scene<Route> {

    override val key: Any = entry.contentKey
    override val entries: List<NavEntry<Route>> = listOf(entry)
    override val content: @Composable () -> Unit = {
        var count by rememberSaveable { mutableIntStateOf(value = 0) }
        Column {
            BasicText(text = "Раскладка: $count", modifier = Modifier.clickable { count += 1 })
            entry.Content()
        }
    }
}
