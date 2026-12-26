package io.github.nakulov.strata.dagger.ksp.forgotten

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.entry.CustomScreenTypesReader
import io.github.nakulov.strata.dagger.ksp.injected.InjectedClasses

// Классы экранов с @Inject, которые не называет ни одно объявление модуля: такой класс молча не использовался бы, даже
// если экран с теми же View и ViewModel объявлен без него. screenBase — базовый класс Strata: у экрана и у контейнера
// он разный, а entryFunctionName — имя функции, которой такой класс объявляют.
internal class ForgottenScreens(
    codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    screenBase: String,
    fileName: String,
    private val entryFunctionName: String,
) {

    private val typesReader = CustomScreenTypesReader(screenBase)
    private val injected = InjectedClasses(
        codeGenerator,
        screenBase,
        fileName,
    )
    private val declared = mutableSetOf<TypeName>()
    private var viewModels = emptyMap<ClassName, ClassName>()

    // Объявление называет экран вместе с параметрами типа, а сравниваются классы.
    fun addDeclared(screen: TypeName) {
        declared += (screen as? ParameterizedTypeName)?.rawType ?: screen
    }

    fun updateInjected(resolver: Resolver) {
        injected.update(resolver)
        viewModels = injected.declarations
            .mapNotNull { screen ->
                val types = typesReader.read(screen.asStarProjectedType())
                types?.let { found -> screen.toClassName() to found.viewModel }
            }
            .toMap()
    }

    fun generateFile() {
        injected.generateFile()
    }

    // ViewModel забытых экранов: причина у них одна с экраном, второе сообщение о ней не нужно.
    fun findViewModels(): List<ClassName> {
        return findForgotten().mapNotNull { screen -> viewModels[screen.toClassName()] }
    }

    fun report() {
        findForgotten().forEach { screen -> logger.error(createMessage(screen), screen) }
    }

    private fun findForgotten(): List<KSClassDeclaration> {
        return injected.declarations
            .filterNot { screen -> screen.toClassName() in declared }
    }

    private fun createMessage(screen: KSClassDeclaration): String {
        val name = screen.simpleName
            .asString()
        return "Экран $name не объявлен: добавь @ScreenEntry с $entryFunctionName<…, $name>(). " +
            "Если это базовый класс, сделай его abstract"
    }
}
