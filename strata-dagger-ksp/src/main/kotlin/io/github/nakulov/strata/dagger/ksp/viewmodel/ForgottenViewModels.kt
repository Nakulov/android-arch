package io.github.nakulov.strata.dagger.ksp.viewmodel

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.Modifier
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createViewModelsFile

// ViewModel с @Inject, которые не называет ни одно объявление модуля: их экран молча не попал бы в приложение.
internal class ForgottenViewModels(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    private val finder = InjectedViewModelFinder()
    private val declared = mutableSetOf<ClassName>()
    private var injected = emptyList<KSClassDeclaration>()
    private var hasViewModelsFile = false

    fun addDeclared(viewModel: ClassName) {
        declared += viewModel
    }

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun updateInjected(resolver: Resolver) {
        injected = finder.find(resolver)
    }

    // При пересборке KSP показывает только изменённые файлы. Файл, который зависит от всех ViewModel, возвращает их в
    // каждую пересборку: иначе удалённое объявление осталось бы незамеченным. Вызывается, когда прочитаны все
    // объявления: до этого не найдена ViewModel, чей базовый класс создаёт другой процессор.
    fun generateFile() {
        if (injected.isEmpty() || hasViewModelsFile) return
        hasViewModelsFile = true
        val sources = injected.mapNotNull { viewModel -> viewModel.containingFile }
            .distinct()
        val dependencies = Dependencies(aggregating = true, sources = sources.toTypedArray())
        val names = injected.map { viewModel -> viewModel.toClassName() }
            .sorted()
        createViewModelsFile(names).writeTo(codeGenerator, dependencies)
    }

    fun report() {
        injected.filterNot { viewModel -> viewModel.toClassName() in declared }
            .forEach { viewModel -> logger.error(createMessage(viewModel), viewModel) }
    }

    private fun createMessage(viewModel: KSClassDeclaration): String {
        val name = viewModel.simpleName
            .asString()
        val message = "Экран с $name не объявлен: добавь @ScreenEntry с createScreenEntry<…, $name>()"
        return if (Modifier.OPEN in viewModel.modifiers) {
            "$message. Если это базовый класс, убери @Inject"
        } else {
            message
        }
    }
}
