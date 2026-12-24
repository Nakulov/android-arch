package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"

// Находит ошибки объявления, все типы которого известны.
internal class EntryMistakes {

    fun find(
        property: KSPropertyDeclaration,
        view: KSType,
        viewModel: KSType,
        types: ScreenTypes,
    ): List<String> {
        val differences = findDifferences(types.view, types.viewModel)
        val viewName = getSimpleName(view)
        val viewClass = view.declaration
        return listOfNotNull(
            PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
            "$viewName не подходит к ${getSimpleName(viewModel)}: ${differences.joinToString()}"
                .takeIf { _ -> differences.isNotEmpty() },
            "Убери @ScreenScope с $viewName: View переживёт поворот и останется со старыми данными"
                .takeIf { _ -> viewClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
        )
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
        val viewName = getSimpleName(view)
        val viewModelName = getSimpleName(viewModel)
        // Короткие имена совпали — разница в пакете или в параметре типа, её видно только в полном имени.
        return if (viewName == viewModelName) {
            "разные $name — ${view.toTypeName()} и ${viewModel.toTypeName()}"
        } else {
            "разные $name — $viewName и $viewModelName"
        }
    }

    private fun getSimpleName(type: KSType): String {
        return type.declaration
            .simpleName
            .asString()
    }
}
