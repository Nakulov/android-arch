package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Экран внутри контейнера: первой объявление называет ViewModel контейнера, остальное — как у экрана, его читает
// contentReader.
internal class NestedContentReader(
    private val contentReader: ContentReader,
) : ContentReader {

    override fun read(types: List<KSType>): ContentReading? {
        val containerViewModel = types.first()
            .expandAlias()
            .declaration as KSClassDeclaration
        val reading = contentReader.read(types.drop(n = 1))
        return reading?.copy(kind = ScreenKind.Nested(containerViewModel = containerViewModel.toClassName()))
    }
}
