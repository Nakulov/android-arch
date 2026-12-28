package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.strata.dagger.ksp.ACTIVITY_BASE
import io.github.nakulov.strata.dagger.ksp.ACTIVITY_PLACE
import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.makeActivityPartsCode

fun makeNotActivity(): String {
    return makeActivityPartsCode(code = "@ActivityEntry class SearchHelper")
}

fun makeNotActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: @ActivityEntry ставится на Activity: унаследуй SearchHelper от InjectedActivity",
    )
}

fun makeAbstractActivity(): String {
    return makeActivityPartsCode(code = "@ActivityEntry abstract class BaseActivity : $ACTIVITY_BASE")
}

fun makeAbstractActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: @ActivityEntry ставится на саму Activity, а не на базовый класс: убери её с BaseActivity",
    )
}
