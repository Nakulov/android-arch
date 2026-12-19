package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.screen.view.ViewState
import kotlinx.coroutines.flow.StateFlow

/**
 * Состояние View из состояния фичи: `override val viewState = viewStateOf(search) { state -> mapper.map(state) }`.
 * Начальное значение — из текущего состояния, дальше — при каждом изменении. Фичи — свои (`features`) и общие от
 * контейнера (`sharedFeatures`) в любом сочетании; фичи нет ни в одном списке ViewModel —
 * [IllegalArgumentException] при создании.
 */
public fun <S1, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    mapFunction: (S1) -> VS,
): StateFlow<VS> {
    val source = StateSource(feature1)
        .map(mapFunction)
    return createViewState(source)
}

/** Состояние View из состояний двух фич; см. `viewStateOf` для одной. */
public fun <S1, S2, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    mapFunction: (S1, S2) -> VS,
): StateFlow<VS> {
    val source = StateSource(feature1)
        .combineWith(StateSource(feature2), mapFunction)
    return createViewState(source)
}

/** Состояние View из состояний трёх фич; см. `viewStateOf` для одной. */
public fun <S1, S2, S3, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    feature3: FeatureHandle<*, S3>,
    mapFunction: (S1, S2, S3) -> VS,
): StateFlow<VS> {
    val source = StateSource(feature1)
        .combineWith(
            StateSource(feature2),
            StateSource(feature3),
            mapFunction,
        )
    return createViewState(source)
}

/** Состояние View из состояний четырёх фич; см. `viewStateOf` для одной. */
public fun <S1, S2, S3, S4, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    feature3: FeatureHandle<*, S3>,
    feature4: FeatureHandle<*, S4>,
    mapFunction: (S1, S2, S3, S4) -> VS,
): StateFlow<VS> {
    val first = StateSource(feature1)
        .combineWith(StateSource(feature2)) { value1, value2 -> Pair(value1, value2) }
    val second = StateSource(feature3)
        .combineWith(StateSource(feature4)) { value3, value4 -> Pair(value3, value4) }
    val source = first.combineWith(second) { left, right ->
        mapFunction(
            left.first,
            left.second,
            right.first,
            right.second,
        )
    }
    return createViewState(source)
}

/** Состояние View из состояний пяти фич; см. `viewStateOf` для одной. */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    feature3: FeatureHandle<*, S3>,
    feature4: FeatureHandle<*, S4>,
    feature5: FeatureHandle<*, S5>,
    mapFunction: (S1, S2, S3, S4, S5) -> VS,
): StateFlow<VS> {
    val first = StateSource(feature1)
        .combineWith(
            StateSource(feature2),
            StateSource(feature3),
        ) { value1, value2, value3 -> Triple(value1, value2, value3) }
    val second = StateSource(feature4)
        .combineWith(StateSource(feature5)) { value4, value5 -> Pair(value4, value5) }
    val source = first.combineWith(second) { left, right ->
        mapFunction(
            left.first,
            left.second,
            left.third,
            right.first,
            right.second,
        )
    }
    return createViewState(source)
}

/** Состояние View из состояний шести фич; см. `viewStateOf` для одной. */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, S6, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    feature3: FeatureHandle<*, S3>,
    feature4: FeatureHandle<*, S4>,
    feature5: FeatureHandle<*, S5>,
    feature6: FeatureHandle<*, S6>,
    mapFunction: (S1, S2, S3, S4, S5, S6) -> VS,
): StateFlow<VS> {
    val first = StateSource(feature1)
        .combineWith(
            StateSource(feature2),
            StateSource(feature3),
        ) { value1, value2, value3 -> Triple(value1, value2, value3) }
    val second = StateSource(feature4)
        .combineWith(
            StateSource(feature5),
            StateSource(feature6),
        ) { value4, value5, value6 -> Triple(value4, value5, value6) }
    val source = first.combineWith(second) { left, right ->
        mapFunction(
            left.first,
            left.second,
            left.third,
            right.first,
            right.second,
            right.third,
        )
    }
    return createViewState(source)
}

/** Состояние View из состояний семи фич; см. `viewStateOf` для одной. */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, S6, S7, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    feature3: FeatureHandle<*, S3>,
    feature4: FeatureHandle<*, S4>,
    feature5: FeatureHandle<*, S5>,
    feature6: FeatureHandle<*, S6>,
    feature7: FeatureHandle<*, S7>,
    mapFunction: (S1, S2, S3, S4, S5, S6, S7) -> VS,
): StateFlow<VS> {
    val first = StateSource(feature1)
        .combineWith(
            StateSource(feature2),
            StateSource(feature3),
        ) { value1, value2, value3 -> Triple(value1, value2, value3) }
    val second = StateSource(feature4)
        .combineWith(
            StateSource(feature5),
            StateSource(feature6),
        ) { value4, value5, value6 -> Triple(value4, value5, value6) }
    val source = first.combineWith(second, StateSource(feature7)) { left, middle, value7 ->
        mapFunction(
            left.first,
            left.second,
            left.third,
            middle.first,
            middle.second,
            middle.third,
            value7,
        )
    }
    return createViewState(source)
}

/** Состояние View из состояний восьми фич; см. `viewStateOf` для одной. */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, S6, S7, S8, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    feature3: FeatureHandle<*, S3>,
    feature4: FeatureHandle<*, S4>,
    feature5: FeatureHandle<*, S5>,
    feature6: FeatureHandle<*, S6>,
    feature7: FeatureHandle<*, S7>,
    feature8: FeatureHandle<*, S8>,
    mapFunction: (S1, S2, S3, S4, S5, S6, S7, S8) -> VS,
): StateFlow<VS> {
    val first = StateSource(feature1)
        .combineWith(
            StateSource(feature2),
            StateSource(feature3),
        ) { value1, value2, value3 -> Triple(value1, value2, value3) }
    val second = StateSource(feature4)
        .combineWith(
            StateSource(feature5),
            StateSource(feature6),
        ) { value4, value5, value6 -> Triple(value4, value5, value6) }
    val third = StateSource(feature7)
        .combineWith(StateSource(feature8)) { value7, value8 -> Pair(value7, value8) }
    val source = first.combineWith(second, third) { left, middle, right ->
        mapFunction(
            left.first,
            left.second,
            left.third,
            middle.first,
            middle.second,
            middle.third,
            right.first,
            right.second,
        )
    }
    return createViewState(source)
}
