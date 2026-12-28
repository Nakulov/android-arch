package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.strata.dagger.ksp.ACTIVITY_BASE
import io.github.nakulov.strata.dagger.ksp.ACTIVITY_PLACE
import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.START_ROUTE
import io.github.nakulov.strata.dagger.ksp.makeActivityPartsCode

fun makeMistakenActivity(): String {
    return makeActivityPartsCode(
        code = """@ActivityEntry(stack = FilterStack::class) private class MainActivity : $ACTIVITY_BASE { $START_ROUTE }
        private interface FilterStack : Stack""",
        viewScope = "@ScreenScope",
        partScope = "@StackScope",
    )
}

fun makeMistakenActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: MainActivity не может быть private: сделай её internal",
        "$ACTIVITY_PLACE: Стек FilterStack не может быть private: приложение его не увидит, убери private",
        "$ACTIVITY_PLACE: Убери @ScreenScope с MainView: View переживёт поворот и останется со старыми данными",
        "$ACTIVITY_PLACE: Убери @StackScope с MainViewModel: один объект достался бы всем экранам стека",
        "$ACTIVITY_PLACE: Убери @StackScope с MainRouter: один объект достался бы всем экранам стека",
    )
}
