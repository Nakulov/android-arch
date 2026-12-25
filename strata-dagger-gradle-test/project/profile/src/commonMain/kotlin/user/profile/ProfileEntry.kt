package user.profile

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.profile.main.viewmodel.ProfileViewModel
import user.shared.PlainView

@ScreenEntry
internal val profileEntry = createScreenEntry<ProfileRoute, PlainView, ProfileViewModel>()
