package user.shared.feature.plain

import io.github.nakulov.strata.core.actor.Actor
import user.shared.feature.plain.model.PlainAction
import user.shared.feature.plain.model.PlainState

// Обработчиков нет, потому что нет действий.
internal class PlainActor : Actor<PlainAction, PlainState, PlainAction>()
