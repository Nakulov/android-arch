package user.shared.feature.plain

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.news.NoNavigation
import user.shared.feature.plain.model.PlainAction
import user.shared.feature.plain.model.PlainState
import javax.inject.Inject

// Пустая: тесты проверяют сборку графа, а не логику экрана.
class PlainFeature
@Inject constructor() :
    Feature<PlainAction, PlainState, PlainAction, NoNavigation>(
        initialState = PlainState,
        actor = PlainActor(),
        reducer = { state, _ -> state },
    )
