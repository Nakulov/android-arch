package user.shared

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

// Экраны проекта пустые: тесты проверяют сборку графа, а не показ.
class PlainView
@Inject constructor() : StrataView<PlainViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: PlainViewState, actions: NoActions) {
        // Показывать нечего.
    }
}
