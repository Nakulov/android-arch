package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// session: ViewModel получает общий объект стека, а не создаёт свой.
class SuggestionsViewModel
@Inject constructor(
    private val probe: PartsProbe,
    val session: SuggestionsSession,
) : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = "Подсказки"))

    override val actions: NoActions = NoActions

    init {
        probe.onCreated(VIEW_MODEL_PART)
    }

    override fun onCleared() {
        probe.onReleased(VIEW_MODEL_PART)
    }
}
