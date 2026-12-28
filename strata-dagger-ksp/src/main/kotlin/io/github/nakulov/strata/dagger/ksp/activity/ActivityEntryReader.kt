package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
import io.github.nakulov.strata.dagger.ksp.symbol.readClasses
import io.github.nakulov.strata.dagger.ksp.symbol.readResult

private const val CREATE_PARAMS = "createParams"

// Читает класс с @ActivityEntry в модель. Типы частей — результаты функций InjectedActivity, увиденных из наследника:
// параметры типа промежуточных базовых классов подставляет сам KSP.
internal class ActivityEntryReader {

    // null — один из типов ещё не найден.
    fun read(activity: KSClassDeclaration): ActivityEntryModel? {
        val annotation = requireNotNull(activity.findAnnotation(StrataTypes.ACTIVITY_ENTRY))
        val modules = annotation.readClasses(name = "modules")
        val stack = annotation.getArgument(name = "stack") as? KSType
        val base = activity.findSuperClass(StrataTypes.INJECTED_ACTIVITY)
        if (modules == null || stack == null || base == null) return null
        val activityType = activity.asStarProjectedType()
        val (view, viewModel, router) = listOf(
            "createView",
            "createViewModel",
            "createRouter",
        ).map { name ->
            readResult(
                base,
                name,
                activityType,
            )
        }
        val params = readParams(activity, activityType)
        val types = listOf(
            stack,
            view,
            viewModel,
            router,
            params,
        )
        if (types.any { type -> type.isUnresolved() }) return null
        return ActivityEntryModel(
            activity = activity.toClassName(),
            stack = stack.expandAlias()
                .toClassName(),
            view = view.toTypeName(),
            viewModel = viewModel.expandAlias()
                .toClassName(),
            router = router.expandAlias()
                .toTypeName(),
            modules = modules,
            params = findParamsName(params),
        )
    }

    // Тип данных называет сам наследник или его базовый класс: у InjectedActivity он ещё Any.
    private fun readParams(activity: KSClassDeclaration, activityType: KSType): KSType {
        val function = activity.getAllFunctions()
            .first { function ->
                val simpleName = function.simpleName
                simpleName.asString() == CREATE_PARAMS
            }
        val createParams = function.asMemberOf(activityType)
        return requireNotNull(createParams.returnType)
    }

    private fun findParamsName(params: KSType): TypeName? {
        return params.expandAlias()
            .toTypeName()
            .takeIf { type -> type != UNIT && type != ANY }
    }
}
