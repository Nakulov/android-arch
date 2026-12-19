package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// Состояние фич для viewStateOf: поток, текущее значение и фичи-источники. Текущее значение — начальное состояние
// View без ожидания первого элемента; фичи — для проверки, что они из features или sharedFeatures ViewModel.
// Сочетания по две и по три дают любое число фич до восьми — типизированно, без приведений.
internal class StateSource<T>(
    val features: List<FeatureHandle<*, *>>,
    val flow: Flow<T>,
    private val valueSupplier: () -> T,
) {

    constructor(feature: FeatureHandle<*, T>) : this(
        features = listOf(feature),
        flow = feature.state,
        valueSupplier = {
            feature.state
                .value
        },
    )

    fun getValue(): T {
        return valueSupplier()
    }

    fun <R> map(transformFunction: (T) -> R): StateSource<R> {
        return StateSource(
            features = features,
            flow = flow.map { value -> transformFunction(value) },
            valueSupplier = { transformFunction(getValue()) },
        )
    }

    fun <B, R> combineWith(second: StateSource<B>, transformFunction: (T, B) -> R): StateSource<R> {
        return StateSource(
            features = features + second.features,
            flow = combine(flow, second.flow) { value, secondValue -> transformFunction(value, secondValue) },
            valueSupplier = { transformFunction(getValue(), second.getValue()) },
        )
    }

    fun <B, C, R> combineWith(
        second: StateSource<B>,
        third: StateSource<C>,
        transformFunction: (T, B, C) -> R,
    ): StateSource<R> {
        return StateSource(
            features = features + second.features + third.features,
            flow = combine(
                flow,
                second.flow,
                third.flow,
            ) { value, secondValue, thirdValue -> transformFunction(value, secondValue, thirdValue) },
            valueSupplier = {
                transformFunction(
                    getValue(),
                    second.getValue(),
                    third.getValue(),
                )
            },
        )
    }
}
