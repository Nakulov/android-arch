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
    val project = UserProject(directory = tempdir())
    val wrongProject = UserProject(directory = tempdir())

    withGivens(
        nameFn = { case -> case.arg1 },
        // Одна сборка на все приложения: модули собираются один раз. Android-приложение падает с Duplicate class,
        // если модули создали один и тот же класс, а тест search — если граф в тесте не видит зависимостей history.
        case(
            arg1 = "приложения и тест модуля экранов",
            arg2 = makeAppTasks(),
            arg3 = makeAppsBuild(),
        ),
        case(
            arg1 = "третий модуль экранов без правки кода приложения",
            arg2 = makeProfileArguments(),
            arg3 = makeProfileBuild(),
        ),
    ) { _, arguments, expected ->
        `when` {
            val build = project.createBuild(arguments)
            then {
                build shouldBe expected
            }
        }
    }

    given(name = "приложение с плагином модуля экранов") {
        wrongProject.replaceAppPlugin()
        `when` {
            val errors = wrongProject.findStrataErrors(listOf(element = ":app-desktop:run"))
            then {
                errors shouldBe makeAppPluginMissing()
            }
        }
    }
})
