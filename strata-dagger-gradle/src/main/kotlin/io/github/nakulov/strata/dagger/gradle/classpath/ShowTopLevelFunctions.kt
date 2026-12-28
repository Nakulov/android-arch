package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.Project
import org.gradle.api.artifacts.type.ArtifactTypeDefinition
import org.gradle.api.attributes.Usage
import org.gradle.api.file.FileCollection
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

private const val ANDROID_CLASSES = "android-classes-jar"

// Возвращает компилятору функции верхнего уровня из библиотек Android. В варианте для запуска Android-плагин убирает
// из jar их список (META-INF/*.kotlin_module), поэтому рядом нужен и вариант для сборки.
internal fun Project.showTopLevelFunctions(configurationName: String, compileTaskName: String) {
    tasks.withType(KotlinJvmCompile::class.java)
        .matching { task -> task.name == compileTaskName }
        .configureEach { task ->
            task.libraries
                .from(findApiClasses(configurationName))
        }
}

// lenient — не у каждой зависимости есть классы Android в варианте для сборки: такие пропускаются.
private fun Project.findApiClasses(configurationName: String): FileCollection {
    val api = objects.named(Usage::class.java, Usage.JAVA_API)
    return configurations.getByName(configurationName)
        .incoming
        .artifactView { view ->
            view.withVariantReselection()
            view.lenient(/* lenient = */ true)
            view.attributes
                .attribute(Usage.USAGE_ATTRIBUTE, api)
                .attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ANDROID_CLASSES)
        }
        .files
}
