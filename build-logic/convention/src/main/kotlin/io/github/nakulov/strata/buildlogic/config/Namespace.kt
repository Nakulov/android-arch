package io.github.nakulov.strata.buildlogic.config

import org.gradle.api.Project

private const val PATH_SEPARATOR = ':'
private const val WORD_SEPARATOR = '-'
private const val PACKAGE_SEPARATOR = '.'

// :strata-core → io.github.nakulov.strata.core, :sample:app-android → io.github.nakulov.strata.sample.app.android.
internal fun Project.createNamespace(): String {
    val suffix = path.removePrefix(prefix = PATH_SEPARATOR.toString())
        .removePrefix(prefix = StrataBuild.MODULE_PREFIX)
        .replace(oldChar = PATH_SEPARATOR, newChar = PACKAGE_SEPARATOR)
        .replace(oldChar = WORD_SEPARATOR, newChar = PACKAGE_SEPARATOR)
    return StrataBuild.GROUP + PACKAGE_SEPARATOR + suffix
}
