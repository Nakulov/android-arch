package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.screen.view.ViewState
import kotlinx.coroutines.flow.StateFlow

/**
 * Строит состояние View из состояния фичи.
 *
 * ### Как работает
 * Значение есть сразу, дальше оно пересчитывается при каждом изменении фичи. Есть варианты для числа фич от одной до
 * восьми. Фичи — свои (`features`) и общие от контейнера (`sharedFeatures`) в любом сочетании.
 *
 * ### Пример
 * ```
 * override val viewState: StateFlow<SearchViewState> = viewStateOf(search) { state ->
 *     SearchViewState(results = state.results)
 * }
 * ```
 *
 * @param S1 состояние фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состоянию фичи собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если фичи нет ни в `features`, ни в `sharedFeatures`
 */
public fun <S1, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    mapFunction: (S1) -> VS,
): StateFlow<VS> {
    val source = StateSource(feature1)
        .map(mapFunction)
    return createViewState(source)
}

/**
 * Строит состояние View из состояний двух фич. Пересчитывает его при изменении любой из них.
 *
 * ### Пример
 * ```
 * override val viewState: StateFlow<SearchViewState> = viewStateOf(search, filter) { searchState, filterState ->
 *     SearchViewState(results = searchState.results, category = filterState.category)
 * }
 * ```
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
public fun <S1, S2, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
    feature1: FeatureHandle<*, S1>,
    feature2: FeatureHandle<*, S2>,
    mapFunction: (S1, S2) -> VS,
): StateFlow<VS> {
    val source = StateSource(feature1)
        .combineWith(StateSource(feature2), mapFunction)
    return createViewState(source)
}

/**
 * Строит состояние View из состояний трёх фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature3 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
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

/**
 * Строит состояние View из состояний четырёх фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature3 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature4 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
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

/**
 * Строит состояние View из состояний пяти фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature3 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature4 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature5 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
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

/**
 * Строит состояние View из состояний шести фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param S6 состояние шестой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature3 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature4 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature5 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature6 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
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

/**
 * Строит состояние View из состояний семи фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param S6 состояние шестой фичи
 * @param S7 состояние седьмой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature3 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature4 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature5 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature6 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature7 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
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

/**
 * Строит состояние View из состояний восьми фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param S6 состояние шестой фичи
 * @param S7 состояние седьмой фичи
 * @param S8 состояние восьмой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature2 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature3 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature4 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature5 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature6 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature7 фича из `features` или `sharedFeatures` этой ViewModel
 * @param feature8 фича из `features` или `sharedFeatures` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет ни в `features`, ни в `sharedFeatures`
 */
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
