package io.github.nakulov.strata.dagger.ksp.index

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.code.StrataNames

// Находит модули экранов по указателям подключённых модулей.
internal class IndexReader {

    // Чтение пакета в KSP помечено экспериментальным: другого способа найти классы подключённых модулей у него нет.
    // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
    @OptIn(KspExperimental::class)
    fun readModules(resolver: Resolver): List<ClassName> {
        return resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
            .flatMap { declaration -> declaration.annotations }
            .filter { annotation -> isModuleIndex(annotation) }
            .map { annotation -> readModule(annotation) }
            .sorted()
            .toList()
    }

    private fun isModuleIndex(annotation: KSAnnotation): Boolean {
        val moduleIndex = StrataNames.moduleIndex
        val type = annotation.annotationType
        return type.resolve()
            .declaration
            .qualifiedName
            ?.asString() == moduleIndex.canonicalName
    }

    private fun readModule(annotation: KSAnnotation): ClassName {
        val module = annotation.arguments
            .first()
            .value as KSType
        return module.toClassName()
    }
}
