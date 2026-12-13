package io.github.nakulov.strata.navigation.tree

import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.serializer

private val STATE_SERIALIZER = serializer<NavigationState>()

// Строка, а не Bundle: SavedStateHandle хранит её на всех платформах, а тесты не зависят от Android.
internal class NavigationStateCodec(
    serializersModule: SerializersModule,
) {

    // Открыт тесту формата: он проверяет именно этот Json, а не копию его настроек.
    val json = Json { this.serializersModule = serializersModule }

    fun encode(state: NavigationState): String {
        return json.encodeToString(STATE_SERIALIZER, state)
    }

    fun decode(text: String): NavigationState {
        return json.decodeFromString(STATE_SERIALIZER, text)
    }
}
