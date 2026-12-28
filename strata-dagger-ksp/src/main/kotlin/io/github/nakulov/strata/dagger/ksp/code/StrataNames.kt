package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

private const val DAGGER = "io.github.nakulov.strata.dagger"
private const val DAGGER_ACTIVITY = "$DAGGER.activity"
private const val DAGGER_CONTAINER = "$DAGGER.container"
private const val DAGGER_SCOPE = "$DAGGER.scope"
private const val DAGGER_SCREEN = "$DAGGER.screen"
private const val DAGGER_STACK = "$DAGGER.stack"
private const val NAVIGATION_HOLDER = "io.github.nakulov.strata.navigation.holder"
private const val NAVIGATION_SCREEN = "io.github.nakulov.strata.navigation.screen"
private const val SCREEN_HOST = "io.github.nakulov.strata.screen.host"
private const val SCREEN_LOG = "io.github.nakulov.strata.screen.log"
private const val SCREEN_NEWS = "io.github.nakulov.strata.screen.news"
private const val SCREEN_VIEW = "io.github.nakulov.strata.screen.view"
private const val SCREEN_VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel"

// Классы Strata — по полным именам: процессор не зависит от библиотеки, её подключает модуль экрана.
internal object StrataNames {

    // Общий пакет указателей всех модулей: по нему приложение находит экраны и контракты.
    const val INDEX_PACKAGE = "$DAGGER.index"

    // Модуль, который пользователь подключает к компоненту с @StrataApp.
    const val APP_MODULE = "StrataAppModule"

    val generatedApi = ClassName(DAGGER, "StrataDaggerGeneratedApi")
    val moduleIndex = ClassName(INDEX_PACKAGE, "ModuleIndex")
    val contractIndex = ClassName(INDEX_PACKAGE, "ContractIndex")
    val injectedIndex = ClassName(INDEX_PACKAGE, "InjectedIndex")
    val activityIndex = ClassName(INDEX_PACKAGE, "ActivityIndex")
    val activityComponent = ClassName(DAGGER_ACTIVITY, "ActivityComponent")
    val activityComponentFactory = ClassName(DAGGER_ACTIVITY, "ActivityComponentFactory")
    val activityFactories = ClassName.bestGuess(StrataTypes.ACTIVITY_FACTORIES)
    val activityStackComponent = ClassName(DAGGER_ACTIVITY, "ActivityStackComponent")
    val activityRouterFactory = ClassName(DAGGER_ACTIVITY, "ActivityRouterFactory")
    val activityViewFactory = ClassName(DAGGER_ACTIVITY, "ActivityViewFactory")
    val mainStack = ClassName(DAGGER_STACK, "MainStack")
    val stackComponent = ClassName(DAGGER_STACK, "StackComponent")
    val stackFactory = ClassName(DAGGER_STACK, "StackFactory")
    val stackLifecycle = ClassName(DAGGER_STACK, "StackLifecycle")
    val stackScope = ClassName.bestGuess(StrataTypes.STACK_SCOPE)
    val noScreensModule = ClassName(DAGGER_STACK, "NoScreensModule")
    val screenScope = ClassName.bestGuess(StrataTypes.SCREEN_SCOPE)
    val rememberInjectedScreen = MemberName(DAGGER_SCOPE, simpleName = "rememberInjectedScreen")
    val screenParts = ClassName.bestGuess(StrataTypes.SCREEN_PARTS)
    val routerFactory = ClassName(DAGGER_SCREEN, "RouterFactory")
    val noNavigationModule = ClassName(DAGGER_SCREEN, "NoNavigationModule")
    val plainScreen = MemberName(DAGGER_SCREEN, simpleName = "plainScreen")
    val createPlainContainerScreen = MemberName(DAGGER_CONTAINER, simpleName = "createPlainContainerScreen")
    val screenFactory = ClassName(NAVIGATION_SCREEN, "ScreenFactory")
    val screen = MemberName(NAVIGATION_SCREEN, simpleName = "screen")
    val container = MemberName(NAVIGATION_SCREEN, simpleName = "container")
    val activity = MemberName(NAVIGATION_SCREEN, simpleName = "activity")
    val navigator = ClassName(NAVIGATION_HOLDER, "Navigator")
    val navigationHolder = ClassName(NAVIGATION_HOLDER, "NavigationHolder")
    val activityCloser = ClassName(SCREEN_HOST, "ActivityCloser")
    val stackSlot = ClassName(SCREEN_VIEW, "StackSlot")
    val logger = ClassName(SCREEN_LOG, "StrataScreenLogger")
    val noNavigationRouter = ClassName(SCREEN_NEWS, "NoNavigationRouter")
    val requireViewModel = MemberName(
        SCREEN_VIEW_MODEL,
        simpleName = "requireViewModel",
        isExtension = true,
    )
}
