package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.specs.Spec
import java.io.File

// Отбирает из зависимостей теста классы его же модуля: они лежат в папке сборки модуля.
internal class OwnClasses(
    private val buildDirectory: File,
) : Spec<File> {

    override fun isSatisfiedBy(element: File): Boolean {
        return element.startsWith(buildDirectory)
    }
}
