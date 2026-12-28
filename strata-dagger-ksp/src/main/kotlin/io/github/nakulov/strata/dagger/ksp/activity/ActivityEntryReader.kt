package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.ClassName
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
private const val INTENT = "android.content.Intent"

// Читает класс с @ActivityEntry в модель. Типы частей — результаты функций InjectedActivity, увиденных из наследника:
// параметры типа промежуточных базовых классов подставляет сам KSP.
internal class ActivityEntryReader {

    fun read(activity: KSClassDeclaration): ActivityReading {
        val simpleName = activity.simpleName
        val name = simpleName.asString()
        val base = activity.findSuperClass(StrataTypes.INJECTED_ACTIVITY)
        val hasUnresolvedSuperType = activity.getAllSuperTypes()
            .any { type -> type.isUnresolved() }
        return when {
            hasUnresolvedSuperType -> ActivityReading.Unresolved

            base == null ->
                createRejected(message = "@ActivityEntry ставится на Activity: унаследуй $name от InjectedActivity")

            activity.isAbstract() -> createRejected(
                message = "@ActivityEntry ставится на саму Activity, а не на базовый класс: убери её с $name",
            )

            else -> readParts(activity, base)
        }
    }

    private fun createRejected(message: String): ActivityReading {
        return ActivityReading.Rejected(messages = listOf(message))
    }

    private fun readParts(activity: KSClassDeclaration, base: KSClassDeclaration): ActivityReading {
        val annotation = requireNotNull(activity.findAnnotation(StrataTypes.ACTIVITY_ENTRY))
        val modules = annotation.readClasses(name = "modules")
        val stack = annotation.getArgument(name = "stack") as? KSType
        val params = readParams(activity)
        val isUnresolved = listOfNotNull(stack, params).any { type -> type.isUnresolved() }
        if (modules == null || stack == null || isUnresolved) return ActivityReading.Unresolved
        val stackClass = stack.expandAlias()
            .declaration as KSClassDeclaration
        val parts = createParts(base, activity.asStarProjectedType())
        val messages = findActivityMessages(
            activity,
            stackClass,
            parts,
        )
        if (messages.isNotEmpty()) return ActivityReading.Rejected(messages = messages)
        val entry = createModel(
            activity = activity,
            stack = stackClass.toClassName(),
            parts = parts,
            modules = modules,
            params = findParamsName(params),
        )
        return ActivityReading.Ready(entry = entry)
    }

    private fun createParts(base: KSClassDeclaration, activityType: KSType): ActivityParts {
        val view = readResult(
            base,
            name = "createView",
            activityType,
        )
        val viewModel = readResult(
            base,
            name = "createViewModel",
            activityType,
        )
        val router = readResult(
            base,
            name = "createRouter",
            activityType,
        )
        return ActivityParts(
            view = view.expandAlias(),
            viewModel = viewModel.expandAlias(),
            router = router.expandAlias(),
        )
    }

    // Тип данных называет сам наследник или его базовый класс: у InjectedActivity он ещё Any.
    private fun readParams(activity: KSClassDeclaration): KSType {
        val function = activity.getAllFunctions()
            .first { function -> isCreateParams(function) }
        val createParams = function.asMemberOf(activity.asStarProjectedType())
        return requireNotNull(createParams.returnType)
    }

    // Одного имени мало: у Activity может быть своя перегрузка с другими параметрами.
    private fun isCreateParams(function: KSFunctionDeclaration): Boolean {
        val simpleName = function.simpleName
        if (simpleName.asString() != CREATE_PARAMS) return false
        val intent = function.parameters
            .singleOrNull()
            ?.type
            ?.resolve()
            ?.expandAlias()
            ?.declaration
            ?.qualifiedName
        return intent?.asString() == INTENT
    }

    private fun findParamsName(params: KSType): TypeName? {
        return params.expandAlias()
            .toTypeName()
            .takeIf { type -> type != UNIT && type != ANY }
    }

    private fun createModel(
        activity: KSClassDeclaration,
        stack: ClassName,
        parts: ActivityParts,
        modules: List<ClassName>,
        params: TypeName?,
    ): ActivityEntryModel {
        return ActivityEntryModel(
            activity = activity.toClassName(),
            stack = stack,
            view = parts.view
                .toTypeName(),
            viewModel = parts.viewModel
                .toClassName(),
            router = parts.router
                .toTypeName(),
            modules = modules,
            params = params,
        )
    }
}
