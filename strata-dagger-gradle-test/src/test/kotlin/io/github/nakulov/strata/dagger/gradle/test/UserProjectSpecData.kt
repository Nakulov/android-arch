package io.github.nakulov.strata.dagger.gradle.test

private const val DESKTOP_RUN = ":app-desktop:run"
private const val SUCCESS = "SUCCESS"
private const val HISTORY_MODULE = "HistoryEntryModule::class,"
private const val SEARCH_MODULE = "SearchEntryModule::class,"

fun makeAppTasks(): List<String> {
    return listOf(
        ":app-android:assembleDebug",
        DESKTOP_RUN,
        ":search:desktopTest",
    )
}

fun makeProfileArguments(): List<String> {
    return listOf(DESKTOP_RUN, "-PwithProfile")
}

// history к приложению не подключён: он приходит через search.
internal fun makeAppsBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(
            SUCCESS,
            SUCCESS,
            SUCCESS,
        ),
        screens = listOf(HISTORY_MODULE, SEARCH_MODULE),
    )
}

internal fun makeProfileBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        screens = listOf(
            HISTORY_MODULE,
            "ProfileEntryModule::class,",
            SEARCH_MODULE,
        ),
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        "user/app/AppComponent.kt:10: @StrataApp — только в модуле приложения: подключи к нему плагин " +
            "io.github.nakulov.strata.dagger.app",
    )
}
