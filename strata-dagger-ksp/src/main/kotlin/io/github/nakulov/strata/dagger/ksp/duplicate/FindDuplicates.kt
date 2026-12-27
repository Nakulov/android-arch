package io.github.nakulov.strata.dagger.ksp.duplicate

// Сравниваются полные имена: классы с одним коротким именем в разных пакетах — разные.
internal fun findDuplicates(declared: List<Declared>): List<Duplicate> {
    return declared.groupBy { declaration -> declaration.key }
        .values
        .filter { same -> same.size > 1 }
        .map { same ->
            val first = same.first()
            Duplicate(
                kind = first.kind,
                name = first.name,
                entries = same.map { declaration -> declaration.entry },
                stack = first.stack,
            )
        }
}
