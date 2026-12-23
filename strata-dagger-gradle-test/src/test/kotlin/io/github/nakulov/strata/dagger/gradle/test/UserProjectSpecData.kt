package io.github.nakulov.strata.dagger.gradle.test

const val PROJECT_DIR = "project"
const val DESKTOP_PROJECT_DIR = "desktop-project"
const val ANDROID_ASSEMBLE = ":app-android:assembleDebug"
const val DESKTOP_RUN = ":app-desktop:run"
private const val SUCCESS = "SUCCESS"
private const val HISTORY_ROUTE = "HistoryRoute"
private const val SEARCH_ROUTE = "SearchRoute"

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
    return UserBuild(
        outcomes = listOf(SUCCESS),
        androidScreens = emptyList(),
        desktopRoutes = listOf(
            HISTORY_ROUTE,
            "ProfileRoute",
            SEARCH_ROUTE,
        ),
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
