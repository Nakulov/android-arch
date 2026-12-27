package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModel

// Держит стек в хранилище Activity или окна: поворот его не пересоздаёт.
internal class StackHolder(
    val stack: StrataStack,
) : ViewModel()
