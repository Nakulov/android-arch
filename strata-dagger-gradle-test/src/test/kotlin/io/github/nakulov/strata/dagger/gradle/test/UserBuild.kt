package io.github.nakulov.strata.dagger.gradle.test

// Итог сборки проекта пользователя: исходы названных задач и экраны, которые попали в StrataAppModule.
internal data class UserBuild(
    val outcomes: List<String>,
    val screens: List<String>,
)
