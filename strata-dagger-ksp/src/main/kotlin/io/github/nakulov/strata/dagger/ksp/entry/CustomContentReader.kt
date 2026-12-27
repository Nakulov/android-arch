package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Экран со своим классом: объявление называет только класс. screenBase — базовый класс: у контейнера он свой.
internal class CustomContentReader(
    screenBase: String,
) : ContentReader {

    private val typesReader = CustomScreenTypesReader(screenBase)
    private val mistakes = CustomScreenMistakes()

    override fun read(types: List<KSType>): ContentReading? {
        val screen = types.single()
            .expandAlias()
        val screenTypes = typesReader.read(screen) ?: return null
        val content = ScreenContent.Custom(
            screen = screen.toTypeName(),
            viewModel = screenTypes.viewModel,
            router = screenTypes.router,
        )
        return ContentReading(content = content, messages = mistakes.find(screen, screenTypes.viewModelAndRouter))
    }
}
