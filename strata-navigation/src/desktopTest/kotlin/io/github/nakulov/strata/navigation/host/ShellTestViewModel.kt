package io.github.nakulov.strata.navigation.host

import androidx.lifecycle.ViewModel

// ViewModel оболочки контейнера: label показывает экрану, чью ViewModel он получил.
class ShellTestViewModel(
    val label: String,
) : ViewModel()
