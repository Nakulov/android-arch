package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.router.HomeNavigation

// Фича главного экрана: по id пункта находит маршрут; переход — News в Router.
internal class HomeFeature(
    items: List<HomeItem>,
) : Feature<HomeAction, HomeState, HomeAction, HomeNavigation>(
    initialState = HomeState(items = items),
    actor = HomeActor(),
    reducer = { state, _ -> state },
    postProcessor = createReactions {
        on<HomeAction.OpenItem> { openItem, state ->
            // first, а не find: id не из списка — ошибка в коде, молча она не проходит.
            val openedItem = state.items
                .first { item -> item.id == openItem.id }
            out(HomeNavigation.OpenRoute(route = openedItem.route))
        }
    },
)
