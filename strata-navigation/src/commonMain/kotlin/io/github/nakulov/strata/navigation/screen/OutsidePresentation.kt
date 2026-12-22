package io.github.nakulov.strata.navigation.screen

import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.metadata

// Запись чужой Activity ничего не рисует, под ней остаётся виден открывший: пока Activity открывается и после её
// ответа не мелькает пустой экран. Рисует её OutsideSceneStrategy хоста; по ней же PushReducer узнаёт такую запись.
internal class OutsidePresentation : Presentation {

    // По ключу стратегия узнаёт запись чужой Activity.
    companion object Key : NavMetadataKey<OutsidePresentation>

    override val metadata: Map<String, Any>
        get() = metadata { put(Key, this@OutsidePresentation) }
}
