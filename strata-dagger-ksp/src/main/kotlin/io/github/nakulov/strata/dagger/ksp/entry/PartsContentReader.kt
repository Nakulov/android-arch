package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Экран без своего класса: объявление называет View и ViewModel. viewBase — базовый класс View: у контейнера он свой.
internal class PartsContentReader(
    viewBase: String,
) : ContentReader {

    private val typesReader = ScreenTypesReader(viewBase)
    private val mistakes = EntryMistakes()

    override fun read(types: List<KSType>): ContentReading? {
        val view = types.first()
            .expandAlias()
        val viewModel = types.last()
            .expandAlias()
        val screenTypes = typesReader.read(view, viewModel) ?: return null
        val content = ScreenContent.Parts(
            view = types.first()
                .toTypeName(),
            viewModel = viewModel.toClassName(),
            router = screenTypes.router
                .toTypeName(),
        )
        val messages = mistakes.find(
            view,
            viewModel,
            screenTypes,
        )
        return ContentReading(content = content, messages = messages)
    }
}
