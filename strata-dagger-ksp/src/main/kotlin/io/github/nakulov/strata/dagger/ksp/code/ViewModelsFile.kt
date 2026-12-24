package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec

private const val FILE_NAME = "StrataViewModels"

// Файл Kotlin без классов, а не ресурс: ресурс с одним именем из двух модулей не дал бы собрать Android-приложение.
// Комментарий перечисляет ViewModel, которые KSP при пересборке заново показывает процессору.
internal fun createViewModelsFile(viewModels: List<ClassName>): FileSpec {
    val names = viewModels.joinToString(separator = "\n") { viewModel -> viewModel.canonicalName }
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, FILE_NAME)
        .addFileComment(format = "%L", names)
        .build()
}
