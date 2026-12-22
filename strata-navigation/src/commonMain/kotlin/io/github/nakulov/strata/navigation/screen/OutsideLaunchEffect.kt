package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

// Запускает чужую Activity один раз за жизнь записи. Флаг — в rememberSaveable записи: поворот и убийство процесса
// запуск не повторяют, ответ придёт в восстановленный лаунчер. Запуск — в корутине эффекта: лаунчер к этому времени
// уже зарегистрирован эффектом rememberLauncherForActivityResult.
@Composable
internal fun OutsideLaunchEffect(launchAction: () -> Unit) {
    var isLaunched by rememberSaveable { mutableStateOf(value = false) }
    val currentLaunchAction by rememberUpdatedState(launchAction)
    LaunchedEffect(Unit) {
        if (isLaunched) return@LaunchedEffect
        isLaunched = true
        currentLaunchAction()
    }
}
