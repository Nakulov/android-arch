package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.getFunction
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Как и у ScreenTypesReader, параметры типа промежуточных базовых классов подставляет сам KSP. screenBase — базовый
// класс Strata: у экрана и у контейнера он разный, а функции частей называются одинаково.
internal class CustomScreenTypesReader(
    private val screenBase: String,
) {

    // null — базовый класс или один из типов ещё не найден.
    fun read(screen: KSType): CustomScreenTypes? {
        val declaration = screen.declaration as KSClassDeclaration
        val base = declaration.findSuperClass(screenBase) ?: return null
        val viewModel = readResult(
            screen,
            base,
            name = "createViewModel",
        )
        val router = readResult(
            screen,
            base,
            name = "createRouter",
        )
        if (viewModel.isUnresolved() || router.isUnresolved()) return null
        val viewModelClass = viewModel.expandAlias()
            .declaration as KSClassDeclaration
        return CustomScreenTypes(
            viewModel = viewModelClass.toClassName(),
            router = router.toTypeName(),
            viewModelAndRouter = listOf(viewModel, router),
        )
    }

    private fun readResult(
        screen: KSType,
        base: KSClassDeclaration,
        name: String,
    ): KSType {
        val function = base.getFunction(name, screen)
        return requireNotNull(function.returnType)
    }
}
