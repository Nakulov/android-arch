package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createInjectedIndexFile
import io.github.nakulov.strata.dagger.ksp.entry.CustomScreenTypesReader
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// ViewModel и свои классы экранов с @Inject из самого модуля. Объявление может лежать в другом модуле, поэтому модуль
// их только записывает в указатели, а сверяет приложение.
internal class OwnInjectedClasses(
    private val codeGenerator: CodeGenerator,
) {

    val classes: Set<InjectedClass>
        get() = found.toSet()

    private val viewModelFinder = InjectedClassFinder(StrataTypes.VIEW_MODEL)
    private val screenBases = listOf(StrataTypes.INJECTED_SCREEN, StrataTypes.INJECTED_CONTAINER_SCREEN)
    private val found = mutableSetOf<InjectedClass>()

    // Вызывается в каждом проходе: базовый класс мог создать другой процессор, тогда наследник виден только теперь.
    fun update(resolver: Resolver) {
        viewModelFinder.find(resolver)
            .forEach { viewModel -> add(viewModel, viewModel = null) }
        screenBases.forEach { base -> updateScreens(resolver, base) }
    }

    private fun updateScreens(resolver: Resolver, base: String) {
        val typesReader = CustomScreenTypesReader(base)
        InjectedClassFinder(base).find(resolver)
            .forEach { screen ->
                // Тип ещё не найден — класс запишется на следующем проходе: указатель создают один раз.
                typesReader.read(screen.asStarProjectedType())
                    ?.let { types -> add(screen, types.viewModel) }
            }
    }

    private fun add(declaration: KSClassDeclaration, viewModel: ClassName?) {
        val className = declaration.toClassName()
        val viewModelName = viewModel?.canonicalName
            .orEmpty()
        val injected = InjectedClass(name = className.canonicalName, viewModel = viewModelName)
        if (found.add(injected)) {
            // aggregating: приложение сверяет классы при каждой правке, а KSP при пересборке показывает только
            // изменённые файлы и те, от которых зависят такие указатели.
            val source = requireNotNull(declaration.containingFile)
            val dependencies = Dependencies(aggregating = true, source)
            createInjectedIndexFile(className, viewModel).writeTo(codeGenerator, dependencies)
        }
    }
}
