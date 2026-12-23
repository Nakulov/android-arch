package user.profile

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView
import user.shared.PlainViewModel

@ScreenEntry
internal val profileEntry = screenEntry<ProfileRoute, PlainView, PlainViewModel>()
