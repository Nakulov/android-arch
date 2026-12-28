package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

// Возвращает тесту internal-классы его модуля. После showRuntimeDependencies Android-плагин отдаёт тесту другой jar с
// классами модуля, и Kotlin уже не считает их своими.
internal fun Project.showOwnInternals(compileTaskName: String) {
    val ownClasses = OwnClasses(
        layout.buildDirectory
            .get()
            .asFile,
    )
    tasks.withType(KotlinJvmCompile::class.java)
        .matching { task -> task.name == compileTaskName }
        .configureEach { task ->
            val classes = task.libraries
                .filter(ownClasses)
            task.friendPaths
                .from(classes)
        }
}
