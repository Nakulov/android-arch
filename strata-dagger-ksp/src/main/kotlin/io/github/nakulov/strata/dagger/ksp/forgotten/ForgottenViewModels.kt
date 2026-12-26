package io.github.nakulov.strata.dagger.ksp.forgotten

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.Modifier
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.injected.InjectedClasses
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// ViewModel с @Inject, которые не называет ни одно объявление модуля: их экран молча не попал бы в приложение.
internal class ForgottenViewModels(
    codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    private val injected = InjectedClasses(
        codeGenerator,
        StrataTypes.VIEW_MODEL,
        fileName = "StrataViewModels",
    )
    private val declared = mutableSetOf<ClassName>()

    fun addDeclared(viewModel: ClassName) {
        declared += viewModel
    }

    fun updateInjected(resolver: Resolver) {
        injected.update(resolver)
    }

    fun generateFile() {
        injected.generateFile()
    }

    fun report() {
        injected.declarations
            .filterNot { viewModel -> viewModel.toClassName() in declared }
            .forEach { viewModel -> logger.error(createMessage(viewModel), viewModel) }
    }

    private fun createMessage(viewModel: KSClassDeclaration): String {
        val name = viewModel.simpleName
            .asString()
        val message = "Экран с $name не объявлен: добавь @ScreenEntry с createScreenEntry<…, $name>() или " +
            "createContainerEntry<…, $name>()"
        return if (Modifier.OPEN in viewModel.modifiers) {
            "$message. Если это базовый класс, убери @Inject"
        } else {
            message
        }
    }
}
