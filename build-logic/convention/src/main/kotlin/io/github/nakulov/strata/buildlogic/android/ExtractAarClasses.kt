package io.github.nakulov.strata.buildlogic.android

import org.gradle.api.artifacts.transform.InputArtifact
import org.gradle.api.artifacts.transform.TransformAction
import org.gradle.api.artifacts.transform.TransformOutputs
import org.gradle.api.artifacts.transform.TransformParameters
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.work.DisableCachingByDefault
import java.io.File
import java.util.zip.ZipFile

private const val CLASSES_JAR = "classes.jar"

/**
 * Достаёт классы из aar: модуль без плагина Android иначе не подключит Android-библиотеку.
 */
@DisableCachingByDefault(because = "Распаковать архив быстрее, чем достать его из кеша")
abstract class ExtractAarClasses : TransformAction<TransformParameters.None> {

    @get:InputArtifact
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val aar: Provider<FileSystemLocation>

    override fun transform(outputs: TransformOutputs) {
        val aarFile = aar.get()
            .asFile
        val classesFile = outputs.file("${aarFile.nameWithoutExtension}.jar")
        ZipFile(aarFile).use { archive -> extractClasses(archive, classesFile) }
    }

    private fun extractClasses(archive: ZipFile, classesFile: File) {
        archive.getInputStream(archive.getEntry(CLASSES_JAR))
            .use { input ->
                classesFile.outputStream()
                    .use { output -> input.copyTo(output) }
            }
    }
}
