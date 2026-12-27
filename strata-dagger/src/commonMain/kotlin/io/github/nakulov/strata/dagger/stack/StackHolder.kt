package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Держит стек в хранилище Activity или окна: поворот его не пересоздаёт.
internal class StackHolder(
    val stack: StrataStack,
    private val lifecycle: StackLifecycle,
) : ViewModel() {

    // Хранилище отпускает ViewModel в порядке создания, а стек создан раньше экранов. Main, а не Main.immediate:
    // подписчики ждут следующей задачи главного потока, когда хранилище уже отпустило и экраны.
    override fun onCleared() {
        CoroutineScope(Dispatchers.Main).launch { lifecycle.close() }
    }
}
