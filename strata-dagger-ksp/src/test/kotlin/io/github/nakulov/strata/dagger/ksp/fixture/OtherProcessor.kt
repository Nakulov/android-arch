package io.github.nakulov.strata.dagger.ksp.fixture

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated

private const val GENERATED_CODE = """
package search

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.navigation.contract.ScreenContract
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import javax.inject.Inject

class GeneratedRouter @Inject constructor(
    logger: StrataScreenLogger,
) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {

    override fun onNavigation(news: NoNavigation) = Unit
}

class GeneratedState : ViewState

fun interface GeneratedContract : ScreenContract<Unit>

@Module
object GeneratedModule {

    @Provides
    fun provideTitle(): String = "title"
}

abstract class GeneratedViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
)
"""

// Чужой процессор: создаёт Router, состояние, контракт, модуль Dagger и базовую ViewModel, которых ещё нет, когда
// объявление читается первый раз.
// Исключение KT-TEST-6: мок не подойдёт — компилятору нужен настоящий файл, и создать его можно только один раз.
internal class OtherProcessor(
    private val codeGenerator: CodeGenerator,
) : SymbolProcessor {

    private var isCreated = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        if (!isCreated) {
            isCreated = true
            codeGenerator.createNewFile(
                dependencies = Dependencies(aggregating = false),
                packageName = "search",
                fileName = "GeneratedParts",
            )
                .bufferedWriter()
                .use { writer -> writer.write(GENERATED_CODE) }
        }
        return emptyList()
    }
}
