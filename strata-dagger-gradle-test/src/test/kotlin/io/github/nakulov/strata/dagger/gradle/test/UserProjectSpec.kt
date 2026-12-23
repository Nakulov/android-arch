package io.github.nakulov.strata.dagger.gradle.test

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

// Проект пользователя целиком: опубликованные плагины, библиотека и процессор.
class UserProjectSpec : BehaviorSpec({
    val project = UserProject(directory = tempdir())

    given(name = "desktop-приложение с модулем экранов") {
        `when` {
            val build = project.createBuild(listOf(element = ":app-desktop:run"))
            then {
                build shouldBe makeDesktopBuild()
            }
        }
    }
})
