package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createClassesFile

// Наследники baseName с @Inject из самого модуля. fileName — сводный файл, который возвращает их в каждую пересборку.
internal class InjectedClasses(
    private val codeGenerator: CodeGenerator,
    baseName: String,
    private val fileName: String,
) {

    var declarations = emptyList<KSClassDeclaration>()
        private set

    private val finder = InjectedClassFinder(baseName)
    private var hasClassesFile = false

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun update(resolver: Resolver) {
        declarations = finder.find(resolver)
    }

    // При пересборке KSP показывает только изменённые файлы. Файл, который зависит от всех этих классов, возвращает их
    // в каждую пересборку: иначе удалённое объявление осталось бы незамеченным. Вызывается, когда прочитаны все
    // объявления: до этого не найден класс, чей базовый класс создаёт другой процессор.
    fun generateFile() {
        if (declarations.isEmpty() || hasClassesFile) return
        hasClassesFile = true
        val sources = declarations.mapNotNull { declaration -> declaration.containingFile }
            .distinct()
        val dependencies = Dependencies(aggregating = true, sources = sources.toTypedArray())
        val names = declarations.map { declaration -> declaration.toClassName() }
            .sorted()
        createClassesFile(fileName, names).writeTo(codeGenerator, dependencies)
    }
}
