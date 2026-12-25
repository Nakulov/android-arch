package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType

// Читает содержимое экрана: у каждой формы объявления — свой читатель.
internal fun interface ContentReader {

    // types — типы объявления после маршрута и данных. null — один из типов ещё не найден.
    fun read(types: List<KSType>): ContentReading?
}
