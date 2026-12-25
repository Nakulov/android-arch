package io.github.nakulov.strata.dagger.ksp.duplicate

// Сравниваются полные имена: классы с одним коротким именем в разных пакетах — разные.
internal fun findDuplicates(declared: List<Declared>): List<Duplicate> {
    return declared.groupBy { declaration -> declaration.kind to declaration.name }
        .filterValues { same -> same.size > 1 }
        .map { (key, same) ->
            val (kind, name) = key
            Duplicate(
                kind = kind,
                name = name,
                entries = same.map { declaration -> declaration.entry },
            )
        }
}
