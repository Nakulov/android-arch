package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec

// Модуль Dagger с модулями одного стека: `FilterStack` → `FilterStackModules`. Его подключает приложение, поэтому сами
// модули стека могут быть internal.
internal fun createStackModulesFile(stack: ClassName, modules: List<ClassName>): FileSpec {
    val name = getStackModulesName(stack)
    return FileSpec.builder(name)
        .addType(createIncludingModule(name, modules))
        .build()
}
