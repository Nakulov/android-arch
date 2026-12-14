package io.github.nakulov.strata.screen.saving

import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.SavedState
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.savedState
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.saving.StateDecoder
import io.github.nakulov.strata.core.saving.StateEncoder
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

private const val KEY_PREFIX = "strata.feature."
private const val INDEX_SEPARATOR = "#"

// Ключ — полное имя класса и номер среди фич этого класса: перестановка фич разных классов ключи не меняет,
// сохранённая модель не попадает в фичу другого класса, ключ читается в отладке.
internal class FeatureStorage(
    private val handle: SavedStateHandle,
) {

    private val encoder = object : StateEncoder<SavedState> {

        override fun <T> encode(serializer: SerializationStrategy<T>, value: T): SavedState {
            return encodeToSavedState(serializer, value)
        }
    }

    fun restore(features: List<Feature<*, *, *, *>>) {
        createKeys(features)
            .forEach { (key, feature) -> feature.restoreState(createDecoder(handle.get<SavedState>(key))) }
    }

    // Модель кодируется, когда хранилище сохраняется, а не при каждом изменении состояния.
    fun register(features: List<Feature<*, *, *, *>>) {
        createKeys(features)
            .forEach { (key, feature) -> handle.setSavedStateProvider(key, createProvider(feature)) }
    }

    private fun createKeys(features: List<Feature<*, *, *, *>>): List<Pair<String, Feature<*, *, *, *>>> {
        val classCounts = mutableMapOf<String, Int>()
        return features.map { feature ->
            val className = checkNotNull(feature::class.qualifiedName) {
                "Фича без имени класса не сохраняется: $feature"
            }
            val index = classCounts.getOrElse(className) { 0 }
            classCounts[className] = index + 1
            val key = KEY_PREFIX + className + INDEX_SEPARATOR + index
            Pair(key, feature)
        }
    }

    private fun createProvider(feature: Feature<*, *, *, *>): SavedStateRegistry.SavedStateProvider {
        return SavedStateRegistry.SavedStateProvider { feature.saveState(encoder) ?: savedState() }
    }

    private fun createDecoder(saved: SavedState?): StateDecoder {
        return object : StateDecoder {

            override fun <T : Any> decode(deserializer: DeserializationStrategy<T>): T? {
                return saved?.let { state -> decodeFromSavedState(deserializer, state) }
            }
        }
    }
}
