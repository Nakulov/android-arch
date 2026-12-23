package io.github.nakulov.strata.dagger.gradle.test

// Итог сборки проекта пользователя: исходы названных задач, экраны из StrataAppModule Android-приложения и маршруты
// экранов, которые запущенное desktop-приложение нашло в своём стеке. Приложения в сборке нет — список пуст.
internal data class UserBuild(
    val outcomes: List<String>,
    val androidScreens: List<String>,
    val desktopRoutes: List<String>,
)
