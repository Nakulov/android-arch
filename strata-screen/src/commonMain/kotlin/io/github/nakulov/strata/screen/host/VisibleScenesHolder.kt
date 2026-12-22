package io.github.nakulov.strata.screen.host

import androidx.lifecycle.ViewModel
import io.github.nakulov.strata.screen.visibility.VisibleScenes

// Счётчик сцен живёт столько же, сколько ViewModel экрана: сцены одной записи берут общий счётчик, а поворот его
// не обнуляет.
internal class VisibleScenesHolder(
    val scenes: VisibleScenes,
) : ViewModel()
