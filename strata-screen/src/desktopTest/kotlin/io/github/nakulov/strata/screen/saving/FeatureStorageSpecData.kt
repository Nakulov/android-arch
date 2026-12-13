package io.github.nakulov.strata.screen.saving

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestActor

const val STORAGE_INITIAL_COUNT = 4
const val STORAGE_SAVED_COUNT = 7
const val STORAGE_SECOND_COUNT = 9
const val STORAGE_FEATURE_KEY = "strata.feature.io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature#0"
const val STORAGE_SECOND_FEATURE_KEY =
    "strata.feature.io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature#1"

// Анонимная фича — без имени класса: сохранить её нельзя. Тип News — Nothing, от изменений фикстуры не зависит.
fun makeAnonymousFeature(): Feature<ScreenTestAction, Int, ScreenTestAction, Nothing> {
    return object : Feature<ScreenTestAction, Int, ScreenTestAction, Nothing>(
        initialState = STORAGE_INITIAL_COUNT,
        actor = ScreenTestActor(),
        reducer = { state, _ -> state },
    ) {}
}
