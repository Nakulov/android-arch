package io.github.nakulov.strata.dagger.ksp.injected

// Класс с @Inject, который должен использовать экран: name — полное имя. viewModel — полное имя ViewModel своего класса
// экрана; у самой ViewModel пусто.
internal data class InjectedClass(
    val name: String,
    val viewModel: String,
)
