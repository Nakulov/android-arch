package io.github.nakulov.strata.dagger.ksp.injected

// Сообщения о классах с @Inject, которых нет ни в одном объявлении приложения. used — полные имена классов из всех
// объявлений. Порядок — по имени: он не зависит от порядка модулей в classpath.
internal fun findUnusedMessages(injected: Set<InjectedClass>, used: Set<String>): List<String> {
    val unused = injected.filterNot { injectedClass -> injectedClass.name in used }
    // Забытый класс экрана и его ViewModel — одна причина, поэтому сообщение только об экране.
    val viewModelsOfUnused = unused.map { injectedClass -> injectedClass.viewModel }
        .toSet()
    return unused.filterNot { injectedClass -> injectedClass.name in viewModelsOfUnused }
        .sortedBy { injectedClass -> injectedClass.name }
        .map { injectedClass -> createMessage(injectedClass) }
}

private fun createMessage(injectedClass: InjectedClass): String {
    val name = injectedClass.name
        .substringAfterLast(delimiter = ".")
    val viewModel = injectedClass.viewModel
    val advice = if (viewModel.isEmpty()) "@ScreenEntry или @ActivityEntry" else "@ScreenEntry"
    return "$name никто не использует: добавь $advice. Если это базовый класс, убери @Inject"
}
