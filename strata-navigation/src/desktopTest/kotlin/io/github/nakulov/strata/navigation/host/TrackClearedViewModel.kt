package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// Исключение KT-TEST-6: ViewModel-заглушка экранов теста хоста. Очистку своей ViewModel записи отмечает
// в событиях: по ней видно, что хост очистил запись.
@Composable
fun TrackClearedViewModel(label: String, events: HostEvents) {
    viewModel<ViewModel> {
        object : ViewModel() {
            override fun onCleared() {
                events.onViewModelCleared(label)
            }
        }
    }
}
