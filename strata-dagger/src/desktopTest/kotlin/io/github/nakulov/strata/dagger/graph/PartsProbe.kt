package io.github.nakulov.strata.dagger.graph

// Кому части экрана и общие объекты сообщают, что созданы и отпущены: в спеке — мок.
interface PartsProbe {

    fun onCreated(part: String)

    fun onReleased(part: String)
}
