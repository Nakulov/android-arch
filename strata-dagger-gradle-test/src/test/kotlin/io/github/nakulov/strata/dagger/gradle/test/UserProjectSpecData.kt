package io.github.nakulov.strata.dagger.gradle.test

const val PROJECT_DIR = "project"
const val DESKTOP_PROJECT_DIR = "desktop-project"
const val ANDROID_ASSEMBLE = ":app-android:assembleDebug"
const val DESKTOP_RUN = ":app-desktop:run"
const val HISTORY_ROUTE = "HistoryRoute"
const val HOME_ROUTE = "HomeRoute"
const val SEARCH_ROUTE = "SearchRoute"
const val FILTER_ROUTE = "FilterRoute"
const val RECENT_ROUTE = "RecentRoute"
private const val SUCCESS = "SUCCESS"
private const val BASE_CLASS = "Если это базовый класс, убери @Inject"
private const val VIEW_MODEL_ADVICE = "никто не использует: добавь @ScreenEntry или @ActivityEntry. $BASE_CLASS"
private const val SEARCH_SOURCES = "search/src/commonMain/kotlin/user/search"
private const val FILTER_ENTRY_PATH = "$SEARCH_SOURCES/FilterEntry.kt"
private const val FILTER_ROUTE_PATH = "$SEARCH_SOURCES/filter/router/FilterRoute.kt"
private const val RECENT_ROUTE_PATH = "$SEARCH_SOURCES/filter/router/RecentRoute.kt"
private const val FILTER_VIEW_MODEL_PATH = "$SEARCH_SOURCES/filter/viewmodel/FilterViewModel.kt"

// Второй экран модуля search. Маршрута два: объявление переключается с одного на другой.
private const val FILTER_VIEW_MODEL_CODE = """package user.search.filter.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

internal class FilterViewModel
@Inject constructor(
    feature: PlainFeature,
) : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState = viewStateOf(feature) { _ -> PlainViewState() }
    override val actions: NoActions = NoActions
}
"""

private const val HISTORY_SOURCES = "history/src/commonMain/kotlin/user/history"
private const val HISTORY_ENTRY_PATH = "$HISTORY_SOURCES/HistoryEntry.kt"
private const val HISTORY_SCREEN_PATH = "$HISTORY_SOURCES/main/HistoryScreen.kt"

// Свойство historyEntry в HISTORY_ENTRY_CODE.
private const val HISTORY_ENTRY_PLACE = "user/history/HistoryEntry.kt:8"

// Компоненты с @StrataApp, desktop и Android: на них стоят сообщения о подключённых модулях.
private const val APP_COMPONENT_PLACE = "user/app/AppComponent.kt:11"
private const val ANDROID_COMPONENT_PLACE = "user/app/AppComponent.kt:12"
private const val HOME_ENTRY_PATH = "home/src/commonMain/kotlin/user/home/HomeEntry.kt"
private const val APP_SOURCES = "app-desktop/src/main/kotlin/user/app"

private const val ACTIVITY_PATH = "app-android/src/main/kotlin/user/app/LaunchActivity.kt"

private const val HISTORY_ENTRY_CODE = """package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import user.history.main.HistoryScreen

@ScreenEntry
internal val historyEntry = createCustomScreenEntry<HistoryRoute, HistoryScreen>()
"""

private const val HOME_ENTRY_CODE = """package user.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry
import user.home.main.HomeScreen
import user.home.main.router.HomeRoute
import user.home.main.router.HomeStacks

@ScreenEntry
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
"""

private const val ARCHIVE_ROUTE_CODE = """package user.history

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object ArchiveRoute : Route
"""

private const val ARCHIVE_CONTRACT_CODE = """package user.history

import io.github.nakulov.strata.dagger.contract.ContractEntry
import user.history.api.HistoryContract

@ContractEntry
internal fun createArchiveContract(): HistoryContract {
    return HistoryContract { _ -> ArchiveRoute }
}
"""

private const val NESTED_ROUTE_CODE = """package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable
import user.history.main.HistoryScreen

object Promo {

    object Sale {

        @Serializable
        data object ItemRoute : Route
    }
}

@ScreenEntry
internal val promoEntry = createCustomScreenEntry<Promo.Sale.ItemRoute, HistoryScreen>()
"""

private const val USER_SESSION_CODE = """package user.shared

class UserSession
"""

private const val SESSION_SCREEN_CODE = """package user.history.main

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView
import user.shared.PlainViewState
import user.shared.UserSession
import javax.inject.Inject

internal class HistoryScreen
@Inject constructor(
    parts: ScreenParts<PlainView, HistoryViewModel, NoNavigationRouter>,
    val session: UserSession,
) : InjectedScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HistoryViewModel>(
    HistoryViewModel::class,
    parts,
)
"""

private const val SESSION_COMPONENT_CODE = """package user.app

import dagger.Component
import user.shared.UserSession

@Component(modules = [SessionModule::class])
interface SessionComponent {

    fun getSession(): UserSession
}
"""

private const val SESSION_MODULE_CODE = """package user.app

import dagger.Module
import dagger.Provides
import user.shared.UserSession

@Module
object SessionModule {

    @Provides
    fun provideSession(): UserSession = UserSession()
}
"""

private const val SESSION_APP_CODE = """package user.app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import user.shared.SuggestStack

@StrataApp
@Component(modules = [StrataAppModule::class], dependencies = [SessionComponent::class])
interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>

    fun getSuggestStack(): StackFactory<SuggestStack>
}
"""

private const val SESSION_ROUTES_CODE = """package user.app

import dagger.Component
import user.history.api.HistoryContract

@Component(modules = [StrataAppModule::class], dependencies = [SessionComponent::class])
internal interface RoutesComponent {

    fun getMainComponents(): MainStackComponent.Factory

    fun getSuggestComponents(): SuggestStackComponent.Factory

    fun getHistoryContract(): HistoryContract
}
"""

private const val SESSION_MAIN_CODE = """package user.app

fun main() {
    val session = DaggerSessionComponent.create()
    val component = DaggerAppComponent.builder()
        .sessionComponent(session)
        .build()
    component.getMainStack()
        .getOrCreate(AppOwner())
    val routes = DaggerRoutesComponent.builder()
        .sessionComponent(session)
        .build()
    printRoutes(routes)
}
"""

fun makeAppTasks(): List<String> {
    return listOf(
        ANDROID_ASSEMBLE,
        DESKTOP_RUN,
        ":search:desktopTest",
        ":home:testAndroidHostTest",
        ":app-android:testDebugUnitTest",
    )
}

fun makeProfileArguments(): List<String> {
    return listOf(DESKTOP_RUN, "-PwithProfile")
}

fun makeNoAndroidTasks(): List<String> {
    return listOf(element = ":desktopMainClasses")
}

// history к приложениям не подключён: он приходит через search.
internal fun makeAppsBuild(): UserBuild {
    return UserBuild(
        outcomes = List(size = 5) { SUCCESS },
        androidModules = listOf(
            "CreateHistoryContractModule::class,",
            "CreateSearchContractModule::class,",
            "HistoryEntryModule::class,",
            "HomeEntryModule::class,",
            "SearchEntryModule::class,",
            "LaunchActivityEntryModule::class,",
            "SuggestEntryModule::class,",
        ),
        desktopRoutes = listOf(
            HISTORY_ROUTE,
            HOME_ROUTE,
            SEARCH_ROUTE,
        ),
        suggestRoutes = listOf(SEARCH_ROUTE),
        contractRoutes = listOf(HISTORY_ROUTE),
    )
}

// Маршрут внутри обычных классов: сами они не маршруты, и код к ним не обращается.
fun makeNestedRoute(): Map<String, String?> {
    return mapOf("$HISTORY_SOURCES/PromoEntry.kt" to NESTED_ROUTE_CODE)
}

// Классы, на именах которых держится библиотека: маршрут, внешние классы вложенного маршрута, стек и фича. По одному на
// каждое правило R8. Внешний класс удалён — полное имя маршрута на Android пишется через `$`, а не через точку.
fun makeNamedClasses(): List<String> {
    return listOf(
        "user.search.SearchRoute",
        "user.history.Promo",
        "user.history.Promo\$Sale",
        "io.github.nakulov.strata.dagger.stack.MainStack",
        "user.shared.feature.plain.PlainFeature",
    )
}

internal fun makeProfileBuild(): UserBuild {
    return makeDesktopBuild(
        HISTORY_ROUTE,
        HOME_ROUTE,
        "ProfileRoute",
        SEARCH_ROUTE,
    )
}

internal fun makeHomeBuild(): UserBuild {
    return makeDesktopBuild(
        HISTORY_ROUTE,
        HOME_ROUTE,
        SEARCH_ROUTE,
    )
}

internal fun makeDesktopBuild(vararg routes: String): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        androidModules = emptyList(),
        desktopRoutes = routes.toList(),
        suggestRoutes = listOf(SEARCH_ROUTE),
        contractRoutes = listOf(HISTORY_ROUTE),
    )
}

// Экран ушёл из основного стека в SuggestStack: чистой сборки для этого не нужно.
internal fun makeMovedScreenBuild(): UserBuild {
    return makeHomeBuild().copy(suggestRoutes = listOf(RECENT_ROUTE, SEARCH_ROUTE))
}

internal fun makeNoAndroidBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        androidModules = emptyList(),
        desktopRoutes = emptyList(),
        suggestRoutes = emptyList(),
        contractRoutes = emptyList(),
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        "$APP_COMPONENT_PLACE: @StrataApp — только в модуле приложения: подключи к нему плагин " +
            "io.github.nakulov.strata.dagger.app",
    )
}

fun makeAddedScreen(): Map<String, String?> {
    return mapOf(
        FILTER_ROUTE_PATH to makeRouteCode(FILTER_ROUTE),
        RECENT_ROUTE_PATH to makeRouteCode(RECENT_ROUTE),
        FILTER_VIEW_MODEL_PATH to FILTER_VIEW_MODEL_CODE,
        FILTER_ENTRY_PATH to makeFilterEntry(FILTER_ROUTE),
    )
}

fun makeChangedRoute(): Map<String, String?> {
    return mapOf(FILTER_ENTRY_PATH to makeFilterEntry(RECENT_ROUTE))
}

fun makeMovedScreen(): Map<String, String?> {
    val entry = makeFilterEntry(RECENT_ROUTE, annotation = "@ScreenEntry(stack = user.shared.SuggestStack::class)")
    return mapOf(FILTER_ENTRY_PATH to entry)
}

fun makeDeletedEntry(): Map<String, String?> {
    return mapOf(FILTER_ENTRY_PATH to null)
}

fun makeDeletedScreen(): Map<String, String?> {
    return mapOf(
        FILTER_ROUTE_PATH to null,
        RECENT_ROUTE_PATH to null,
        FILTER_VIEW_MODEL_PATH to null,
        FILTER_ENTRY_PATH to null,
    )
}

fun makeUnusedViewModel(): List<String> {
    return listOf(element = "$APP_COMPONENT_PLACE: FilterViewModel $VIEW_MODEL_ADVICE")
}

// Объявление и класс экрана — как в самом проекте, без ошибок.
fun makeCorrectHistory(): Map<String, String?> {
    return mapOf(
        HISTORY_ENTRY_PATH to HISTORY_ENTRY_CODE,
        HISTORY_SCREEN_PATH to makeHistoryScreen(declaration = "internal class HistoryScreen\n@Inject constructor("),
    )
}

fun makeManualHistoryScreen(): Map<String, String?> {
    return mapOf(HISTORY_SCREEN_PATH to makeHistoryScreen(declaration = "internal class HistoryScreen("))
}

fun makeManualScreenError(): List<String> {
    return listOf(element = "$HISTORY_ENTRY_PLACE: Добавь @Inject конструктору HistoryScreen: экран создаёт Dagger")
}

fun makeScopedHistoryScreen(): Map<String, String?> {
    val declaration = """@io.github.nakulov.strata.dagger.scope.ScreenScope
internal class HistoryScreen
@Inject constructor("""
    return mapOf(HISTORY_SCREEN_PATH to makeHistoryScreen(declaration))
}

fun makeScopedScreenError(): List<String> {
    return listOf(
        "$HISTORY_ENTRY_PLACE: Убери @ScreenScope с HistoryScreen: экран переживёт поворот вместе со старой " +
            "View",
    )
}

// Activity — как в самом проекте, без ошибок.
fun makeCorrectActivity(): Map<String, String?> {
    val declaration = """@io.github.nakulov.strata.dagger.activity.ActivityEntry
class LaunchActivity"""
    return mapOf(ACTIVITY_PATH to makeLaunchActivity(declaration))
}

fun makeForgottenActivity(): Map<String, String?> {
    return mapOf(ACTIVITY_PATH to makeLaunchActivity(declaration = "class LaunchActivity"))
}

fun makeForgottenActivityError(): List<String> {
    val message = "Добавь @ActivityEntry классу LaunchActivity: части Activity создаёт Dagger"
    return listOf(element = "user/app/LaunchActivity.kt:14: $message")
}

fun makeDeletedActivity(): Map<String, String?> {
    return mapOf(ACTIVITY_PATH to null)
}

fun makeUnusedActivityViewModel(): List<String> {
    return listOf(element = "$ANDROID_COMPONENT_PLACE: LaunchViewModel $VIEW_MODEL_ADVICE")
}

fun makeDeletedHomeEntry(): Map<String, String?> {
    return mapOf(HOME_ENTRY_PATH to null)
}

fun makeReturnedHomeEntry(): Map<String, String?> {
    return mapOf(HOME_ENTRY_PATH to HOME_ENTRY_CODE)
}

// О ViewModel забытого контейнера второго предупреждения нет: причина у них одна.
fun makeUnusedContainer(): List<String> {
    return listOf(element = "$APP_COMPONENT_PLACE: HomeScreen никто не использует: добавь @ScreenEntry. $BASE_CLASS")
}

fun makeReplacedContract(): Map<String, String?> {
    return mapOf(
        "$HISTORY_SOURCES/CreateHistoryContract.kt" to null,
        "$HISTORY_SOURCES/ArchiveRoute.kt" to ARCHIVE_ROUTE_CODE,
        "$HISTORY_SOURCES/CreateArchiveContract.kt" to ARCHIVE_CONTRACT_CODE,
    )
}

// Экраны прежние, а маршрут контракта — уже из новой функции.
internal fun makeReplacedContractBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        androidModules = emptyList(),
        desktopRoutes = listOf(
            HISTORY_ROUTE,
            HOME_ROUTE,
            SEARCH_ROUTE,
        ),
        suggestRoutes = listOf(SEARCH_ROUTE),
        contractRoutes = listOf(element = "ArchiveRoute"),
    )
}

// HistoryScreen просит UserSession, а отдаёт его только SessionComponent: без dependencies граф не соберётся.
fun makeComponentDependency(): Map<String, String?> {
    return mapOf(
        "shared/src/commonMain/kotlin/user/shared/UserSession.kt" to USER_SESSION_CODE,
        HISTORY_SCREEN_PATH to SESSION_SCREEN_CODE,
        "$APP_SOURCES/SessionModule.kt" to SESSION_MODULE_CODE,
        "$APP_SOURCES/SessionComponent.kt" to SESSION_COMPONENT_CODE,
        "$APP_SOURCES/AppComponent.kt" to SESSION_APP_CODE,
        "$APP_SOURCES/RoutesComponent.kt" to SESSION_ROUTES_CODE,
        "$APP_SOURCES/Main.kt" to SESSION_MAIN_CODE,
    )
}

// declaration — объявление класса Activity до двоеточия.
private fun makeLaunchActivity(declaration: String): String {
    return """package user.app

import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.home.launch.viewmodel.LaunchViewModel
import user.search.api.SearchContract
import user.shared.PlainView
import user.shared.PlainViewState
import javax.inject.Inject

$declaration :
    InjectedActivity<PlainViewState, NoEvents, NoActions, NoNavigationRouter, PlainView, LaunchViewModel>(
        LaunchViewModel::class,
    ) {

    override val startRoute: Route
        get() = createStartRoute(search)

    @Inject
    lateinit var search: SearchContract
}
"""
}

// declaration — объявление класса экрана до параметров конструктора.
private fun makeHistoryScreen(declaration: String): String {
    return """package user.history.main

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView
import user.shared.PlainViewState
import javax.inject.Inject

$declaration
    parts: ScreenParts<PlainView, HistoryViewModel, NoNavigationRouter>,
) : InjectedScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HistoryViewModel>(
    HistoryViewModel::class,
    parts,
)
"""
}

private fun makeRouteCode(route: String): String {
    return """package user.search.filter.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object $route : Route
"""
}

private fun makeFilterEntry(route: String, annotation: String = "@ScreenEntry"): String {
    return """package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.search.filter.router.$route
import user.search.filter.viewmodel.FilterViewModel
import user.shared.PlainView

$annotation
internal val filterEntry = createScreenEntry<$route, PlainView, FilterViewModel>()
"""
}
