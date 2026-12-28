package io.github.nakulov.strata.dagger.ksp.symbol

// Полные имена классов Strata, которые нужны нескольким пакетам процессора.
internal object StrataTypes {

    const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
    const val ACTIVITY_ENTRY = "io.github.nakulov.strata.dagger.activity.ActivityEntry"
    const val INJECTED_ACTIVITY = "io.github.nakulov.strata.dagger.activity.InjectedActivity"
    const val ACTIVITY_FACTORIES = "io.github.nakulov.strata.dagger.activity.ActivityFactories"
    const val CONTRACT_ENTRY = "io.github.nakulov.strata.dagger.contract.ContractEntry"
    const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
    const val INJECTED_SCREEN = "io.github.nakulov.strata.dagger.screen.InjectedScreen"
    const val INJECTED_CONTAINER_SCREEN = "io.github.nakulov.strata.dagger.container.InjectedContainerScreen"
    const val SCREEN_PARTS = "io.github.nakulov.strata.dagger.screen.ScreenParts"
    const val SCREEN_SCOPE = "io.github.nakulov.strata.dagger.scope.ScreenScope"
    const val STACK = "io.github.nakulov.strata.dagger.stack.Stack"
    const val STACK_FACTORY = "io.github.nakulov.strata.dagger.stack.StackFactory"
    const val STACK_MODULES = "io.github.nakulov.strata.dagger.stack.StackModules"
    const val STACK_SCOPE = "io.github.nakulov.strata.dagger.stack.StackScope"
}
