package io.github.nakulov.strata.dagger.graph

// Кому части экрана сообщают, что созданы: в спеке — мок.
interface PartsProbe {

    fun onCreated(part: String)
}
