package io.github.nakulov.strata.dagger.ksp.forgotten

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent

// Классы модуля, которые должно назвать объявление экрана: ViewModel и свои классы экранов.
internal class ForgottenClasses(
    codeGenerator: CodeGenerator,
    logger: KSPLogger,
) {

    private val viewModels = ForgottenViewModels(codeGenerator, logger)
    private val screens = ForgottenScreens(codeGenerator, logger)

    fun addDeclared(content: ScreenContent) {
        viewModels.addDeclared(content.viewModel)
        if (content is ScreenContent.Custom) {
            screens.addDeclared(content.screen)
        }
    }

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun updateInjected(resolver: Resolver) {
        viewModels.updateInjected(resolver)
        screens.updateInjected(resolver)
    }

    // Вызывается, когда прочитаны все объявления.
    fun generateFiles() {
        viewModels.generateFile()
        screens.generateFile()
    }

    // Класс экрана без объявления и его ViewModel — одна причина, поэтому сообщение только об экране.
    fun report() {
        screens.findViewModels()
            .forEach { viewModel -> viewModels.addDeclared(viewModel) }
        screens.report()
        viewModels.report()
    }
}
