package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.code.createAppFile
import io.github.nakulov.strata.dagger.ksp.index.IndexReader
import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
import io.github.nakulov.strata.dagger.ksp.route.DuplicateRoute
import io.github.nakulov.strata.dagger.ksp.route.findDuplicateRoutes

private const val APP_PLUGIN_OPTION = "strata.dagger.appPlugin"
private const val MISSING = "missing"
private const val APP_PLUGIN_MISSING =
    "@StrataApp — только в модуле приложения: подключи к нему плагин io.github.nakulov.strata.dagger.app"
private const val APP_MODULE_EXISTS =
    "StrataAppModule в этом пакете уже есть: перенеси компонент с @StrataApp в другой пакет"

// Создаёт StrataAppModule для компонента с @StrataApp.
internal class AppGenerator(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    private val options: Map<String, String>,
) {

    private val indexReader = IndexReader()

    // own — экраны и контракты самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
    fun generate(
        resolver: Resolver,
        apps: List<KSClassDeclaration>,
        own: IndexedModules,
    ) {
        if (apps.isEmpty()) return
        val indexed = indexReader.read(resolver)
        val connected = IndexedModules(
            screens = indexed.screens - own.screens,
            contracts = indexed.contracts - own.contracts,
        )
        val duplicates = findDuplicates(connected.screens, own.screens)
        // Исходников подключённых модулей здесь нет, поэтому ошибка — на компоненте. Компонентов несколько — на первом:
        // причина одна.
        duplicates.forEach { duplicate -> logger.error(duplicate.message, apps.first()) }
        val all = IndexedModules(
            screens = connected.screens + own.screens,
            contracts = connected.contracts + own.contracts,
        )
        apps.groupBy { app -> getPackage(app) }
            .forEach { (packageName, samePackage) ->
                val error = findError(
                    resolver,
                    packageName,
                    samePackage,
                )
                if (error != null) {
                    logger.error(error, samePackage.last())
                } else if (duplicates.isEmpty()) {
                    generateApp(
                        samePackage.first(),
                        packageName,
                        all,
                    )
                }
            }
    }

    private fun findDuplicates(
        connectedScreens: Set<IndexedScreen>,
        ownScreens: Set<IndexedScreen>,
    ): List<DuplicateRoute> {
        // Повтор внутри самого приложения уже показан на строке объявления.
        val ownRouteEntries = ownScreens.map { screen -> screen.routeEntry }
            .distinctBy { routeEntry -> routeEntry.route }
        val routeEntries = connectedScreens.map { screen -> screen.routeEntry } + ownRouteEntries
        return findDuplicateRoutes(routeEntries.sortedBy { routeEntry -> routeEntry.entry })
    }

    private fun findError(
        resolver: Resolver,
        packageName: String,
        apps: List<KSClassDeclaration>,
    ): String? {
        val existing = resolver.getClassDeclarationByName(name = "$packageName.${StrataNames.APP_MODULE}")
        return when {
            options[APP_PLUGIN_OPTION] == MISSING -> APP_PLUGIN_MISSING
            existing != null || apps.size > 1 -> APP_MODULE_EXISTS
            else -> null
        }
    }

    private fun generateApp(
        app: KSClassDeclaration,
        packageName: String,
        modules: IndexedModules,
    ) {
        // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
        val file = createAppFile(
            packageName = packageName,
            screenModules = modules.screens
                .map { screen -> screen.module }
                .sorted(),
            contractModules = modules.contracts
                .map { contract -> contract.module }
                .sorted(),
        )
        // aggregating: новый экран или контракт меняет StrataAppModule, хотя сам компонент не правили.
        val source = requireNotNull(app.containingFile)
        file.writeTo(codeGenerator, Dependencies(aggregating = true, source))
    }

    private fun getPackage(app: KSClassDeclaration): String {
        val packageName = app.packageName
        return packageName.asString()
    }
}
