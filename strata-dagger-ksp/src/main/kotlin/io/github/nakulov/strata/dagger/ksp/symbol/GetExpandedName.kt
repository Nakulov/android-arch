package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.google.devtools.ksp.symbol.Variance

private const val NULLABLE_SUFFIX = "?"

// Полное имя типа с параметрами, в котором раскрыты все typealias. Один и тот же тип получает одно имя, как бы его ни
// записали. parameterNames — что подставить вместо параметров типа, если сам тип записан внутри typealias.
internal fun KSType.getExpandedName(parameterNames: Map<String, String> = emptyMap()): String {
    val argumentNames = arguments.map { argument -> argument.getExpandedName(parameterNames) }
    val name = when (val type = declaration) {
        is KSTypeAlias -> type.getExpandedName(argumentNames)
        is KSTypeParameter -> parameterNames.getValue(getShortName())
        else -> getQualifiedName() + createArgumentsText(argumentNames)
    }
    val isSuffixNeeded = isMarkedNullable && !name.endsWith(NULLABLE_SUFFIX)
    return if (isSuffixNeeded) name + NULLABLE_SUFFIX else name
}

private fun KSTypeAlias.getExpandedName(argumentNames: List<String>): String {
    val parameterNames = typeParameters.map { parameter -> parameter.name }
        .map { name -> name.asString() }
        .zip(argumentNames)
        .toMap()
    return type.resolve()
        .getExpandedName(parameterNames)
}

private fun KSTypeArgument.getExpandedName(parameterNames: Map<String, String>): String {
    if (variance == Variance.STAR) return variance.label
    val argumentType = requireNotNull(type).resolve()
    val name = argumentType.getExpandedName(parameterNames)
    return "${variance.label} $name".trim()
}

private fun createArgumentsText(argumentNames: List<String>): String {
    if (argumentNames.isEmpty()) return ""
    return argumentNames.joinToString(prefix = "<", postfix = ">")
}
