package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.news.ScreenNews
import kotlinx.coroutines.flow.StateFlow

// Все перегрузки viewStateOf; состояние View — значения фич по порядку одной строкой.
// registered — фичи ViewModel, чтобы проверить фичу не из features.
// Подавление согласовано в плане: по параметру на каждую фичу и вызовы viewStateOf с их перечислением.
@Suppress("LongParameterList", "NamedArguments")
class ArityViewModel(
    registered: List<Feature<*, *, *, out ScreenNews>>,
    feature1: ScreenTestFeature,
    feature2: ScreenTestFeature,
    feature3: ScreenTestFeature,
    feature4: ScreenTestFeature,
    feature5: ScreenTestFeature,
    feature6: ScreenTestFeature,
    feature7: ScreenTestFeature,
    feature8: ScreenTestFeature,
) : StrataViewModel<ArityViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
    features = registered,
    eventClass = ScreenTestNews.Shown::class,
) {

    // Действия не проверяются: тест — про состояние View.
    override val actions: ScreenTestActions = object : ScreenTestActions {
        override fun emit(news: ScreenNews) {
            // Тест — про состояние View: News действие не выпускает.
        }
    }

    override val viewState: StateFlow<ArityViewState> = viewStateOf(feature1) { value1 ->
        ArityViewState(values = "$value1")
    }
    val two: StateFlow<ArityViewState> = viewStateOf(feature1, feature2) { value1, value2 ->
        ArityViewState(values = "$value1$value2")
    }
    val three: StateFlow<ArityViewState> = viewStateOf(
        feature1,
        feature2,
        feature3,
    ) { value1, value2, value3 -> ArityViewState(values = "$value1$value2$value3") }
    val four: StateFlow<ArityViewState> = viewStateOf(
        feature1,
        feature2,
        feature3,
        feature4,
    ) { value1, value2, value3, value4 -> ArityViewState(values = "$value1$value2$value3$value4") }
    val five: StateFlow<ArityViewState> = viewStateOf(
        feature1,
        feature2,
        feature3,
        feature4,
        feature5,
    ) { value1, value2, value3, value4, value5 -> ArityViewState(values = "$value1$value2$value3$value4$value5") }
    val six: StateFlow<ArityViewState> = viewStateOf(
        feature1,
        feature2,
        feature3,
        feature4,
        feature5,
        feature6,
    ) { value1, value2, value3, value4, value5, value6 ->
        ArityViewState(values = "$value1$value2$value3$value4$value5$value6")
    }
    val seven: StateFlow<ArityViewState> = viewStateOf(
        feature1,
        feature2,
        feature3,
        feature4,
        feature5,
        feature6,
        feature7,
    ) { value1, value2, value3, value4, value5, value6, value7 ->
        ArityViewState(values = "$value1$value2$value3$value4$value5$value6$value7")
    }
    val eight: StateFlow<ArityViewState> = viewStateOf(
        feature1,
        feature2,
        feature3,
        feature4,
        feature5,
        feature6,
        feature7,
        feature8,
    ) { value1, value2, value3, value4, value5, value6, value7, value8 ->
        ArityViewState(values = "$value1$value2$value3$value4$value5$value6$value7$value8")
    }
}
