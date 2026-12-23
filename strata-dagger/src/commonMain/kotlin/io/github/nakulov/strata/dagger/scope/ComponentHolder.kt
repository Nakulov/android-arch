package io.github.nakulov.strata.dagger.scope

import androidx.lifecycle.ViewModel

// Держит компонент экрана в том же хранилище, что и ViewModel экрана: они живут одинаково.
internal class ComponentHolder<COMPONENT : Any>(
    val component: COMPONENT,
) : ViewModel()
