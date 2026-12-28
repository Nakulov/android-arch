package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSName

// Классы с @Inject, которые никто не использует: приложение сверяет свои классы и классы подключённых модулей.
internal class UnusedClasses(
    private val logger: KSPLogger,
) {

    // Компонент с @StrataApp: на нём стоят предупреждения. null — модуль не приложение, сверять нечего.
    private var app: KSClassDeclaration? = null
    private var appName: KSName? = null

    // Классы подключённых модулей и полные имена классов из их объявлений.
    private var connectedInjected = emptySet<InjectedClass>()
    private var connectedUsed = emptySet<String>()

    fun setConnected(
        app: KSClassDeclaration,
        injected: Set<InjectedClass>,
        used: Set<String>,
    ) {
        this.app = app
        appName = app.qualifiedName
        connectedInjected = injected
        connectedUsed = used
    }

    // Вызывается в каждом проходе: компонент из прошлого прохода KSP показать уже не может и падает, даже если спросить
    // только его имя. Поэтому имя запомнено заранее.
    fun updateApp(resolver: Resolver) {
        app = appName?.let { name -> resolver.getClassDeclarationByName(name) }
    }

    // Вызывается в конце: класс приложения, чью базу создаёт другой процессор, виден только после сборки графа.
    // Предупреждение, а не ошибка: ViewModel из commonMain может использовать приложение только одной платформы.
    // ownInjected и ownUsed — классы самого приложения.
    fun report(ownInjected: Set<InjectedClass>, ownUsed: Set<String>) {
        val checkedApp = app ?: return
        findUnusedMessages(connectedInjected + ownInjected, connectedUsed + ownUsed)
            .forEach { message -> logger.warn(message, checkedApp) }
    }
}
