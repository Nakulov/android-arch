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
            val errors = wrongProject.findStrataErrors(listOf(DESKTOP_RUN))
            then {
                errors shouldBe makeAppPluginMissing()
            }
        }
    }
})
