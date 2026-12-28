package user.home.launch.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

// ViewModel для Activity из модуля приложения. Лежит в androidMain: desktop-приложение предупредило бы, что её никто
// не использует.
class LaunchViewModel
@Inject constructor(
    feature: PlainFeature,
) : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<PlainViewState> = viewStateOf(feature) { _ -> PlainViewState() }
    override val actions: NoActions = NoActions
}
