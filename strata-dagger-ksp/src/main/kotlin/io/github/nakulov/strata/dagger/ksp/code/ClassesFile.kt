package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec

// Файл Kotlin без классов, а не ресурс: ресурс с одним именем из двух модулей не дал бы собрать Android-приложение.
// Комментарий перечисляет классы, которые KSP при пересборке заново показывает процессору.
internal fun createClassesFile(fileName: String, classes: List<ClassName>): FileSpec {
    val names = classes.joinToString(separator = "\n") { className -> className.canonicalName }
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, fileName)
        .addFileComment(format = "%L", names)
        .build()
}
