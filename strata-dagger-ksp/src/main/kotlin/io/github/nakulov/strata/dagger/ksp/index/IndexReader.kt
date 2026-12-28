package io.github.nakulov.strata.dagger.ksp.index

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.injected.InjectedClass
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.getArgument

private const val PACKAGE_SEPARATOR = "."
private const val MODULE = "module"
private const val STACK = "stack"

// Находит экраны, контракты, Activity и классы с @Inject по указателям подключённых модулей.
internal class IndexReader {

    // Чтение пакета в KSP помечено экспериментальным: другого способа найти классы подключённых модулей у него нет.
    @OptIn(KspExperimental::class)
    fun read(resolver: Resolver): IndexedModules {
        val indexes = resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
            .toList()
        val screenAnnotations = findAnnotations(indexes, StrataNames.moduleIndex)
        val activityAnnotations = findAnnotations(indexes, StrataNames.activityIndex)
        return IndexedModules(
            screens = screenAnnotations.map { annotation -> readScreen(annotation) }
                .toSet(),
            contracts = findAnnotations(indexes, StrataNames.contractIndex)
                .map { annotation -> readContract(annotation) }
                .toSet(),
            activities = activityAnnotations.map { annotation -> readActivity(annotation) }
                .toSet(),
            injected = findAnnotations(indexes, StrataNames.injectedIndex)
                .map { annotation -> readInjected(annotation) }
                .toSet(),
            used = (screenAnnotations + activityAnnotations).flatMap { annotation -> readUses(annotation) }
                .toSet(),
        )
    }

    private fun findAnnotations(indexes: List<KSDeclaration>, name: ClassName): List<KSAnnotation> {
        return indexes.mapNotNull { index -> index.findAnnotation(name.canonicalName) }
    }

    private fun readUses(annotation: KSAnnotation): List<String> {
        return (annotation.getArgument(name = "uses") as List<*>).filterIsInstance<String>()
    }

    private fun readActivity(annotation: KSAnnotation): IndexedActivity {
        return IndexedActivity(
            module = readClass(annotation, MODULE),
            activity = annotation.getArgument(name = "activity") as String,
            stack = readClass(annotation, STACK),
        )
    }

    private fun readInjected(annotation: KSAnnotation): InjectedClass {
        return InjectedClass(
            name = annotation.getArgument(name = "name") as String,
            viewModel = annotation.getArgument(name = "viewModel") as String,
        )
    }

    private fun readScreen(annotation: KSAnnotation): IndexedScreen {
        val routeEntry = RouteEntry(
            route = readClass(annotation, name = "route"),
            entry = annotation.getArgument(name = "entry") as String,
            stack = readClass(annotation, STACK),
            ownContainer = findContainer(annotation, name = "ownContainer"),
            parentContainer = findContainer(annotation, name = "parentContainer"),
        )
        return IndexedScreen(module = readClass(annotation, MODULE), routeEntry = routeEntry)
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
