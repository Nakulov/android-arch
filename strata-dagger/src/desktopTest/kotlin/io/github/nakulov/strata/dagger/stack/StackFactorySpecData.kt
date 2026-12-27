package io.github.nakulov.strata.dagger.stack

const val RESULTS_IN_MAIN_MESSAGE =
    "Экран Results объявлен в MainStack, а открыт в SuggestionsStack: открой его в MainStack или объяви и в " +
        "SuggestionsStack"
const val UNDECLARED_MESSAGE =
    "Экран Undeclared не объявлен ни в одном стеке: добавь @ScreenEntry или подключи его модуль к приложению"
