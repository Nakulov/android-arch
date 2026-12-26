package user.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry
import user.home.main.HomeScreen
import user.home.main.router.HomeRoute
import user.home.main.router.HomeStacks

@ScreenEntry
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
