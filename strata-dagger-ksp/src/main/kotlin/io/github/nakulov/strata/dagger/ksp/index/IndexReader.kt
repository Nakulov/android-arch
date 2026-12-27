package io.github.nakulov.strata.dagger.ksp.index

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.getArgument

private const val PACKAGE_SEPARATOR = "."

// Находит экраны и контракты по указателям подключённых модулей.
internal class IndexReader {

    // Чтение пакета в KSP помечено экспериментальным: другого способа найти классы подключённых модулей у него нет.
    @OptIn(KspExperimental::class)
    fun read(resolver: Resolver): IndexedModules {
        val moduleIndex = StrataNames.moduleIndex
        val contractIndex = StrataNames.contractIndex
        val indexes = resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
            .toList()
        return IndexedModules(
            screens = indexes.mapNotNull { index -> index.findAnnotation(moduleIndex.canonicalName) }
                .map { annotation -> readScreen(annotation) }
                .toSet(),
            contracts = indexes.mapNotNull { index -> index.findAnnotation(contractIndex.canonicalName) }
                .map { annotation -> readContract(annotation) }
                .toSet(),
        )
    }

    private fun readScreen(annotation: KSAnnotation): IndexedScreen {
        val routeEntry = RouteEntry(
            route = readClass(annotation, name = "route"),
            entry = annotation.getArgument(name = "entry") as String,
            stack = readClass(annotation, name = "stack"),
            ownContainer = findContainer(annotation, name = "ownContainer"),
            parentContainer = findContainer(annotation, name = "parentContainer"),
        )
        return IndexedScreen(module = readClass(annotation, name = "module"), routeEntry = routeEntry)
    }

    private fun readClass(annotation: KSAnnotation, name: String): ClassName {
        return (annotation.getArgument(name) as KSType).toClassName()
    }

    // Пустая строка в указателе — контейнера нет.
    private fun findContainer(annotation: KSAnnotation, name: String): ClassName? {
        val container = annotation.getArgument(name) as String
        return container.takeIf { value -> value.isNotEmpty() }
            ?.let { value -> parseContainer(value) }
    }

    // Имя записал createIndexFile: вложенный класс отделён от внешнего знаком $.
    private fun parseContainer(name: String): ClassName {
        val packageName = name.substringBeforeLast(PACKAGE_SEPARATOR, missingDelimiterValue = "")
        val simpleNames = name.substringAfterLast(PACKAGE_SEPARATOR)
            .split("$")
        return ClassName(packageName, simpleNames)
    }

    // Порядок — как в ContractIndex: модуль, контракт, имя объявления.
    private fun readContract(annotation: KSAnnotation): IndexedContract {
        val (module, contract, entry) = annotation.arguments
            .map { argument -> argument.value }
        return IndexedContract(
            module = (module as KSType).toClassName(),
            contract = contract as String,
            entry = entry as String,
        )
    }
}
