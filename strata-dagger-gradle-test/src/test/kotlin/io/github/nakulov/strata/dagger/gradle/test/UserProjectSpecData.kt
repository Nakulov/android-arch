package io.github.nakulov.strata.dagger.gradle.test

const val PROJECT_DIR = "project"
const val DESKTOP_PROJECT_DIR = "desktop-project"
const val ANDROID_ASSEMBLE = ":app-android:assembleDebug"
const val DESKTOP_RUN = ":app-desktop:run"
const val HISTORY_ROUTE = "HistoryRoute"
const val SEARCH_ROUTE = "SearchRoute"
const val FILTER_ROUTE = "FilterRoute"
const val RECENT_ROUTE = "RecentRoute"
private const val SUCCESS = "SUCCESS"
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

fun makeAppTasks(): List<String> {
    return listOf(
        ANDROID_ASSEMBLE,
        DESKTOP_RUN,
        ":search:desktopTest",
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
        outcomes = listOf(
            SUCCESS,
            SUCCESS,
            SUCCESS,
        ),
        androidScreens = listOf("HistoryEntryModule::class,", "SearchEntryModule::class,"),
        desktopRoutes = listOf(HISTORY_ROUTE, SEARCH_ROUTE),
    )
}

internal fun makeProfileBuild(): UserBuild {
    return makeDesktopBuild(
        HISTORY_ROUTE,
        "ProfileRoute",
        SEARCH_ROUTE,
    )
}

internal fun makeDesktopBuild(vararg routes: String): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        androidScreens = emptyList(),
        desktopRoutes = routes.toList(),
    )
}

internal fun makeNoAndroidBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        androidScreens = emptyList(),
        desktopRoutes = emptyList(),
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        "user/app/AppComponent.kt:10: @StrataApp — только в модуле приложения: подключи к нему плагин " +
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

fun makeForgottenViewModel(): List<String> {
    return listOf(
        "user/search/filter/viewmodel/FilterViewModel.kt:12: Экран с FilterViewModel не объявлен: добавь " +
            "@ScreenEntry с createScreenEntry<…, FilterViewModel>()",
    )
}

private fun makeRouteCode(route: String): String {
    return """package user.search.filter.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object $route : Route
"""
}

private fun makeFilterEntry(route: String): String {
    return """package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.search.filter.router.$route
import user.search.filter.viewmodel.FilterViewModel
import user.shared.PlainView

@ScreenEntry
internal val filterEntry = createScreenEntry<$route, PlainView, FilterViewModel>()
"""
}
