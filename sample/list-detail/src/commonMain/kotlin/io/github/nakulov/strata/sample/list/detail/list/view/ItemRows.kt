package io.github.nakulov.strata.sample.list.detail.list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val ITEM_PADDING = 16
private const val ITEM_TITLE = "Открыть элемент "
private val SELECTED_COLOR = Color.LightGray

@Composable
internal fun ItemRows(
    items: List<Int>,
    openItemId: Int?,
    itemConsumer: (Int) -> Unit,
) {
    Column {
        items.forEach { id ->
            val isOpen = id == openItemId
            BasicText(
                text = ITEM_TITLE + id,
                modifier = Modifier.fillMaxWidth()
                    .background(if (isOpen) SELECTED_COLOR else Color.White)
                    .selectable(selected = isOpen, onClick = { itemConsumer(id) })
                    .padding(all = ITEM_PADDING.dp),
            )
        }
    }
}
