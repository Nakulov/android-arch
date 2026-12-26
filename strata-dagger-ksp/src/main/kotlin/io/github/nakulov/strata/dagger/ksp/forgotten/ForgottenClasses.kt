package io.github.nakulov.strata.dagger.ksp.forgotten

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Классы модуля, которые должно назвать объявление экрана: ViewModel и свои классы экранов и контейнеров.
internal class ForgottenClasses(
    codeGenerator: CodeGenerator,
    logger: KSPLogger,
) {

    private val viewModels = ForgottenViewModels(codeGenerator, logger)
    private val screens = listOf(
        ForgottenScreens(
            codeGenerator = codeGenerator,
            logger = logger,
            screenBase = StrataTypes.INJECTED_SCREEN,
            fileName = "StrataScreens",
            entryFunctionName = "createCustomScreenEntry",
        ),
        ForgottenScreens(
            codeGenerator = codeGenerator,
            logger = logger,
            screenBase = StrataTypes.INJECTED_CONTAINER_SCREEN,
            fileName = "StrataContainers",
            entryFunctionName = "createCustomContainerEntry",
        ),
    )

    fun addDeclared(content: ScreenContent) {
        viewModels.addDeclared(content.viewModel)
        if (content is ScreenContent.Custom) {
            screens.forEach { forgotten -> forgotten.addDeclared(content.screen) }
        }
    }

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun updateInjected(resolver: Resolver) {
        viewModels.updateInjected(resolver)
        screens.forEach { forgotten -> forgotten.updateInjected(resolver) }
    }

    // Вызывается, когда прочитаны все объявления.
    fun generateFiles() {
        viewModels.generateFile()
        screens.forEach { forgotten -> forgotten.generateFile() }
    }

    // Класс экрана без объявления и его ViewModel — одна причина, поэтому сообщение только об экране.
    fun report() {
        screens.flatMap { forgotten -> forgotten.findViewModels() }
            .forEach { viewModel -> viewModels.addDeclared(viewModel) }
        screens.forEach { forgotten -> forgotten.report() }
        viewModels.report()
    }
}
