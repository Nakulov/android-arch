package io.github.nakulov.strata.dagger.gradle.test

private const val SUCCESS = "SUCCESS"

internal fun makeDesktopBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        screens = listOf(element = "SearchEntryModule::class,"),
    )
}
