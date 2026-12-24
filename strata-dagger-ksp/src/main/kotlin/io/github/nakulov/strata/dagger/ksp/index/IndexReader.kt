package io.github.nakulov.strata.dagger.ksp.index

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Находит экраны по указателям подключённых модулей.
internal class IndexReader {

    // Чтение пакета в KSP помечено экспериментальным: другого способа найти классы подключённых модулей у него нет.
    @OptIn(KspExperimental::class)
    fun readScreens(resolver: Resolver): List<IndexedScreen> {
        return resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
            .flatMap { declaration -> declaration.annotations }
            .filter { annotation -> isModuleIndex(annotation) }
            .map { annotation -> readScreen(annotation) }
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

    // Порядок — как в ModuleIndex: модуль, маршрут, имя объявления.
    private fun readScreen(annotation: KSAnnotation): IndexedScreen {
        val (module, route, entry) = annotation.arguments
            .map { argument -> argument.value }
        return IndexedScreen(
            module = (module as KSType).toClassName(),
            routeEntry = RouteEntry(route = (route as KSType).toClassName(), entry = entry as String),
        )
    }
}
