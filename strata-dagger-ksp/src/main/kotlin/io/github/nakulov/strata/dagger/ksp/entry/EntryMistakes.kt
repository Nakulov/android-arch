package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName

// Находит ошибки в View и ViewModel объявления, все типы которого известны.
internal class EntryMistakes {

    fun find(
        view: KSType,
        viewModel: KSType,
        types: ScreenTypes,
    ): List<String> {
        val differences = findDifferences(types.view, types.viewModel)
        val parts = listOf(
            view,
            viewModel,
            types.router,
        )
        return listOfNotNull(
            "${view.getShortName()} не подходит к ${viewModel.getShortName()}: ${differences.joinToString()}"
                .takeIf { _ -> differences.isNotEmpty() },
            findScopedViewMessage(view),
        ) + findStackScopeMessages(parts)
    }

    private fun findDifferences(view: PartTypes, viewModel: PartTypes): List<String> {
        return listOfNotNull(
            findDifference(
                name = "состояния",
                view.state,
                viewModel.state,
            ),
            findDifference(
                name = "события",
                view.event,
                viewModel.event,
            ),
            findDifference(
                name = "действия",
                view.actions,
                viewModel.actions,
            ),
        )
    }

    private fun findDifference(
        name: String,
        view: KSType,
        viewModel: KSType,
    ): String? {
        // Сравнение в обе стороны, а не ==: тип через typealias — тот же тип.
        if (view.isAssignableFrom(viewModel) && viewModel.isAssignableFrom(view)) return null
        val viewName = view.getShortName()
        val viewModelName = viewModel.getShortName()
        // Короткие имена совпали — разница в пакете или в параметре типа, её видно только в полном имени.
        return if (viewName == viewModelName) {
            "разные $name — ${view.toTypeName()} и ${viewModel.toTypeName()}"
        } else {
            "разные $name — $viewName и $viewModelName"
        }
    }
}
