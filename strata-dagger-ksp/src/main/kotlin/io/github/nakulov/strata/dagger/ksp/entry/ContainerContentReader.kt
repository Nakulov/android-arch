package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Контейнер: первым объявление называет класс стеков, остальное — как у экрана, его читает contentReader.
internal class ContainerContentReader(
    private val contentReader: ContentReader,
) : ContentReader {

    private val mistakes = StacksMistakes()

    override fun read(types: List<KSType>): ContentReading? {
        val stacks = types.first()
            .expandAlias()
        val reading = contentReader.read(types.drop(n = 1)) ?: return null
        return reading.copy(
            kind = ScreenKind.Container(stacks = stacks.toTypeName()),
            messages = mistakes.find(stacks) + reading.messages,
        )
    }
}
