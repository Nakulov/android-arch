package io.github.nakulov.strata.dagger.gradle.test

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

// Проект пользователя целиком: опубликованные плагины, библиотека и процессор.
class UserProjectSpec : BehaviorSpec({
    val project = UserProject(directory = tempdir(), PROJECT_DIR)
    val wrongProject = UserProject(directory = tempdir(), PROJECT_DIR)
    val rebuiltProject = UserProject(directory = tempdir(), PROJECT_DIR)
    val desktopProject = UserProject(directory = tempdir(), DESKTOP_PROJECT_DIR)

    withGivens(
        nameFn = { case -> case.arg1 },
        // Одна сборка на все приложения: модули собираются один раз. Android-приложение падает с Duplicate class,
        // если модули создали один и тот же класс, а тест search — если граф в тесте не видит зависимостей history.
        case(
            arg1 = "приложения и тест модуля экранов",
            arg2 = project,
            arg3 = makeAppTasks(),
            arg4 = makeAppsBuild(),
        ),
        case(
            arg1 = "третий модуль экранов без правки кода приложения",
            arg2 = project,
            arg3 = makeProfileArguments(),
            arg4 = makeProfileBuild(),
        ),
        // Классов Android-плагина в сборке нет: обратись к ним общий код плагина — NoClassDefFoundError.
        case(
            arg1 = "проект, где Android-плагина нет совсем",
            arg2 = desktopProject,
            arg3 = makeNoAndroidTasks(),
            arg4 = makeNoAndroidBuild(),
        ),
    ) { _, userProject, arguments, expected ->
        `when` {
            val build = userProject.createBuild(arguments)
            then {
                build shouldBe expected
            }
        }
    }

    given(name = "приложение с плагином модуля экранов") {
        wrongProject.replaceAppPlugin()
        `when` {
            val errors = wrongProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@StrataApp")
            then {
                errors shouldBe makeAppPluginMissing()
            }
        }
    }

    // Пересборка: все случаи ниже — подряд в одной папке, каждый начинается с результата предыдущего. KSP показывает
    // процессору только изменённые файлы, поэтому на чистой сборке этих ошибок не увидеть.
    withGivens(
        nameFn = { case -> "пересборка: ${case.arg1}" },
        case(
            arg1 = "первая сборка",
            arg2 = emptyMap(),
            arg3 = makeDesktopBuild(
                HISTORY_ROUTE,
                HOME_ROUTE,
                SEARCH_ROUTE,
            ),
        ),
        case(
            arg1 = "экран добавлен",
            arg2 = makeAddedScreen(),
            arg3 = makeDesktopBuild(
                FILTER_ROUTE,
                HISTORY_ROUTE,
                HOME_ROUTE,
                SEARCH_ROUTE,
            ),
        ),
        case(
            arg1 = "маршрут объявления изменён",
            arg2 = makeChangedRoute(),
            arg3 = makeDesktopBuild(
                HISTORY_ROUTE,
                HOME_ROUTE,
                RECENT_ROUTE,
                SEARCH_ROUTE,
            ),
        ),
    ) { _, sources, expected ->
        `when` {
            rebuiltProject.replaceSources(sources)
            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
            then {
                build shouldBe expected
            }
        }
    }

    withGivens(
        nameFn = { case -> "пересборка: ${case.arg1}" },
        case(arg1 = "объявление удалено, ViewModel осталась", arg2 = makeDeletedEntry()),
        case(arg1 = "повтор без правок", arg2 = emptyMap()),
    ) { _, sources ->
        `when` {
            rebuiltProject.replaceSources(sources)
            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
            then {
                errors shouldBe makeForgottenViewModel()
            }
        }
    }

    withGivens(
        nameFn = { case -> "пересборка после ошибки: ${case.arg1}" },
        case(
            arg1 = "объявление возвращено",
            arg2 = makeAddedScreen(),
            arg3 = makeDesktopBuild(
                FILTER_ROUTE,
                HISTORY_ROUTE,
                HOME_ROUTE,
                SEARCH_ROUTE,
            ),
        ),
        case(
            arg1 = "экран удалён целиком",
            arg2 = makeDeletedScreen(),
            arg3 = makeDesktopBuild(
                HISTORY_ROUTE,
                HOME_ROUTE,
                SEARCH_ROUTE,
            ),
        ),
    ) { _, sources, expected ->
        `when` {
            rebuiltProject.replaceSources(sources)
            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
            then {
                build shouldBe expected
            }
        }
    }

    // Перед каждой ошибкой проект собирается без неё: только после удачной сборки KSP покажет один изменённый файл.
    withGivens(
        nameFn = { case -> "пересборка: ${case.arg1}" },
        case(
            arg1 = "объявление удалено, класс экрана остался",
            arg2 = makeDeletedHistoryEntry(),
            arg3 = makeForgottenScreen(),
        ),
        case(
            arg1 = "у класса экрана убран @Inject",
            arg2 = makeManualHistoryScreen(),
            arg3 = makeManualScreenError(),
        ),
        case(
            arg1 = "классу экрана добавлен @ScreenScope",
            arg2 = makeScopedHistoryScreen(),
            arg3 = makeScopedScreenError(),
        ),
    ) { _, sources, expected ->
        rebuiltProject.replaceSources(makeCorrectHistory())
        rebuiltProject.createBuild(listOf(DESKTOP_RUN))
        `when` {
            rebuiltProject.replaceSources(sources)
            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "History")
            then {
                errors shouldBe expected
            }
        }
    }

    withGivens(
        nameFn = { case -> "пересборка своего класса: ${case.arg1}" },
        case(arg1 = "объявление и класс экрана возвращены", arg2 = makeCorrectHistory()),
        case(arg1 = "класс экрана получает объект из dependencies компонента", arg2 = makeComponentDependency()),
    ) { _, sources ->
        `when` {
            rebuiltProject.replaceSources(sources)
            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
            then {
                build shouldBe makeHomeBuild()
            }
        }
    }

    given(name = "пересборка: объявление контейнера удалено, его класс остался") {
        rebuiltProject.replaceSources(makeDeletedHomeEntry())
        `when` {
            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
            then {
                errors shouldBe makeForgottenContainer()
            }
        }
    }
    given(name = "пересборка: объявление контейнера возвращено") {
        rebuiltProject.replaceSources(makeReturnedHomeEntry())
        `when` {
            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
            then {
                build shouldBe makeHomeBuild()
            }
        }
    }

    // Код приложения не меняется: новый контракт попадает в StrataAppModule, а удалённый из него уходит.
    given(name = "пересборка: контракт объявлен новой функцией, прежняя удалена") {
        rebuiltProject.replaceSources(makeReplacedContract())
        `when` {
            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
            then {
                build shouldBe makeReplacedContractBuild()
            }
        }
    }
})
