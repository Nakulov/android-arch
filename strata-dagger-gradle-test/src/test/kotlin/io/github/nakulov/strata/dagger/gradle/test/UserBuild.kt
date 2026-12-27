package io.github.nakulov.strata.dagger.gradle.test

// Итог сборки проекта пользователя: исходы названных задач, модули экранов и контрактов из StrataAppModule
// Android-приложения и то, что запущенное desktop-приложение нашло в своём графе: маршруты экранов основного стека,
// маршруты стека SuggestStack и маршруты контрактов. Приложения в сборке нет — список пуст.
internal data class UserBuild(
    val outcomes: List<String>,
    val androidModules: List<String>,
    val desktopRoutes: List<String>,
    val suggestRoutes: List<String>,
    val contractRoutes: List<String>,
)
