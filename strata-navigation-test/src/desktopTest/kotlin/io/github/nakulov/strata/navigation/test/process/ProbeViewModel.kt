package io.github.nakulov.strata.navigation.test.process

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class ProbeViewModel : ViewModel() {

    val count = mutableStateOf(value = 0)
}
