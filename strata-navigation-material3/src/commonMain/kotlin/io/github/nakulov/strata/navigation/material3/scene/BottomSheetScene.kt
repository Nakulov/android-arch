package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.material3.style.BottomSheetStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

// Запись в ModalBottomSheet поверх предыдущих. NavDisplay держит первую сцену записи, пока sheet на экране, поэтому
// оформление читается из State при отрисовке, а равенство — по записи: новая сцена той же записи — тот же sheet.
@OptIn(ExperimentalMaterial3Api::class)
internal class BottomSheetScene(
    private val entry: NavEntry<Route>,
    override val previousEntries: List<NavEntry<Route>>,
    private val presentation: BottomSheetPresentation,
    private val styleState: State<BottomSheetStyle>,
    private val closer: BottomSheetCloser,
) : OverlayScene<Route> {

    override val key: Any = entry.contentKey
    override val entries: List<NavEntry<Route>> = listOf(entry)
    override val overlaidEntries: List<NavEntry<Route>> = previousEntries
    override val content: @Composable () -> Unit = { SheetContent() }

    private var shownSheetState: SheetState? = null

    // Запись снята: sheet уезжает, потом NavDisplay убирает сцену. Пользователь держит sheet — hide отменяется;
    // отмена здесь оставила бы сцену на экране навсегда, поэтому sheet уходит без анимации.
    override suspend fun onRemove() {
        closer.markClosed()
        try {
            shownSheetState?.hide()
        } catch (_: CancellationException) {
            currentCoroutineContext().ensureActive()
        }
    }

    override fun equals(other: Any?): Boolean {
        return other is BottomSheetScene && key == other.key
    }

    override fun hashCode(): Int {
        return key.hashCode()
    }

    @Composable
    private fun SheetContent() {
        val lifecycleOwner = LocalLifecycleOwner.current
        val scope = rememberCoroutineScope()
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = getEnabledValues(),
        )
        SideEffect { shownSheetState = sheetState }
        val style = styleState.value
        ModalBottomSheet(
            onDismissRequest = {
                closer.close()
                // Над sheet открыт другой экран: спрятанный sheet остался бы невидимым окном — показываем снова.
                if (!closer.isClosed) {
                    scope.launch { sheetState.show() }
                }
            },
            sheetState = sheetState,
            sheetMaxWidth = style.maxWidth,
            sheetGesturesEnabled = presentation.isDismissibleOnSwipe,
            shape = style.shape,
            containerColor = style.containerColor,
            // Касание полоски в ModalBottomSheet закрывает sheet и при выключенных жестах: без свайпа её нет.
            dragHandle = style.dragHandleAction.takeIf { presentation.isDismissibleOnSwipe },
            properties = ModalBottomSheetProperties(
                shouldDismissOnBackPress = presentation.isDismissibleOnBack,
                shouldDismissOnClickOutside = presentation.isDismissibleOnClickOutside,
            ),
        ) {
            // Окно sheet подменяет LocalLifecycleOwner: записи нужен lifecycle её сцены.
            CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
                entry.Content()
            }
        }
    }

    private fun getEnabledValues(): Set<SheetValue> {
        return if (presentation.hasPartialHeight) {
            setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
        } else {
            setOf(SheetValue.Hidden, SheetValue.Expanded)
        }
    }
}
