package io.github.nakulov.strata.dagger.gradle.classpath

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec
import java.io.File

class OwnClassesSpec : BehaviorSpec({
    val ownClasses = OwnClasses(buildDirectory = File(/* pathname = */ "/user/search/build"))

    withGivens(
        nameFn = { case -> "файл: ${case.arg1}" },
        case(arg1 = "/user/search/build/intermediates/classes.jar", arg2 = true),
        case(arg1 = "/user/search-api/build/intermediates/classes.jar", arg2 = false),
        // Имя папки начинается так же, но это другая папка.
        case(arg1 = "/user/search/build-cache/classes.jar", arg2 = false),
    ) { path, expected ->
        shouldReturnTest(expected) { ownClasses.isSatisfiedBy(File(path)) }
    }
})
