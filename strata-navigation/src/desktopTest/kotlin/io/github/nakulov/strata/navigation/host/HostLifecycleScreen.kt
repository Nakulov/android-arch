package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

// Экран теста хоста: сообщает, чей lifecycle запись видит как lifecycle владельца хоста.
@Composable
fun HostLifecycleScreen(events: HostEvents) {
    val hostLifecycleOwner = LocalNavHostLifecycleOwner.current
    LaunchedEffect(hostLifecycleOwner) {
        events.onHostLifecycleOwner(hostLifecycleOwner)
    }
}
