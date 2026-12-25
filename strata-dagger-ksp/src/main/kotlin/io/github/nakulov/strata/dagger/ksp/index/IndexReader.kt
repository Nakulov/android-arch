package io.github.nakulov.strata.dagger.ksp.index

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation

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

    // Порядок — как в ModuleIndex: модуль, маршрут, имя объявления.
    private fun readScreen(annotation: KSAnnotation): IndexedScreen {
        val (module, route, entry) = annotation.arguments
            .map { argument -> argument.value }
        return IndexedScreen(
            module = (module as KSType).toClassName(),
            routeEntry = RouteEntry(route = (route as KSType).toClassName(), entry = entry as String),
        )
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
