package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.avatar.PersonaAvatarCluster
import be.kichi.personaui.components.avatar.PersonaAvatarClusterItem
import be.kichi.personaui.components.card.PersonaSloganBanner
import be.kichi.personaui.components.chrome.PersonaHeroHeader
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.list.PersonaListPanel
import be.kichi.personaui.components.list.PersonaListRow
import be.kichi.personaui.components.list.PersonaMenuDeck
import be.kichi.personaui.components.list.PersonaMenuTile
import be.kichi.personaui.components.list.PersonaSlantedDivider
import be.kichi.personaui.components.list.personaConnectingSpine
import be.kichi.personaui.components.navigation.PersonaBottomBar
import be.kichi.personaui.components.navigation.PersonaNavItem
import be.kichi.personaui.components.navigation.PersonaNavigationRail
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCityscapeSilhouette
import be.kichi.personaui.gallery.icons.StylizedComicBust
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private data class MoreMenuItemSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

private val MoreMenuEntries: ImmutableList<MoreMenuItemSpec> = persistentListOf(
    MoreMenuItemSpec("Accounts", "Manage your accounts", GalleryIcons.Accounts),
    MoreMenuItemSpec("Goals", "Set savings goals", GalleryIcons.Goals),
    MoreMenuItemSpec("Reports", "View detailed reports", GalleryIcons.Reports),
    MoreMenuItemSpec("Notifications", "Manage alerts", GalleryIcons.Notifications),
    MoreMenuItemSpec("Settings", "App preferences", GalleryIcons.Settings),
)

private fun galleryNavItems(): ImmutableList<PersonaNavItem> = persistentListOf(
    PersonaNavItem(
        id = "home",
        label = "Home",
        icon = { PersonaIcon(GalleryIcons.Home, contentDescription = null, modifier = Modifier.size(22.dp)) },
    ),
    PersonaNavItem(
        id = "analytics",
        label = "Analytics",
        icon = { PersonaIcon(GalleryIcons.Analytics, contentDescription = null, modifier = Modifier.size(22.dp)) },
    ),
    PersonaNavItem(
        id = "budget",
        label = "Budget",
        icon = { PersonaIcon(GalleryIcons.Budget, contentDescription = null, modifier = Modifier.size(22.dp)) },
    ),
    PersonaNavItem(
        id = "more",
        label = "More",
        icon = { PersonaIcon(GalleryIcons.More, contentDescription = null, modifier = Modifier.size(22.dp)) },
    ),
)

/**
 * Reproduction of Reference Screen 4 (*More*) assembled purely from
 * `:persona-ui:components` and `:persona-ui:core` with adaptive bottom bar / rail switching.
 */
@Composable
public fun PersonaMoreScreenShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(colors = palette.toColors()) {
        var selectedTabId by remember { mutableStateOf("more") }
        val navItems = remember { galleryNavItems() }

        val useRail = isExpandedViewport()

        PersonaScaffold(
            modifier = modifier.fillMaxSize(),
            backdropPreset = PersonaBackdropPreset.HighlightBurst,
            bottomBar = if (!useRail) {
                {
                    PersonaBottomBar(
                        items = navItems,
                        selectedId = selectedTabId,
                        onSelect = { selectedTabId = it.id },
                    )
                }
            } else {
                null
            },
            navigationRail = if (useRail) {
                {
                    PersonaNavigationRail(
                        items = navItems,
                        selectedId = selectedTabId,
                        onSelect = { selectedTabId = it.id },
                    )
                }
            } else {
                null
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = PersonaTheme.spacing.md),
            ) {
                PersonaHeroHeader(
                    title = "More",
                    heroArt = { StylizedComicBust() },
                )

                Spacer(modifier = Modifier.height(PersonaTheme.spacing.xs))

                PersonaMenuDeck {
                    MoreMenuEntries.forEachIndexed { index, entry ->
                        PersonaMenuTile(
                            title = entry.title,
                            subtitle = entry.subtitle,
                            index = index,
                            onClick = {},
                            leading = {
                                PersonaIcon(
                                    imageVector = entry.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                )
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(PersonaTheme.spacing.md))

                PersonaSloganBanner(
                    slogan = "Plan smart.\nLive better.",
                    artwork = { StylizedCityscapeSilhouette() },
                )

                Spacer(modifier = Modifier.height(PersonaTheme.spacing.lg))
            }
        }
    }
}

/**
 * Secondary chrome and list catalog preview exercising [PersonaTopBar], [PersonaSectionRibbon],
 * [PersonaListPanel], [PersonaAvatarCluster], and [personaConnectingSpine].
 */
@Composable
public fun PersonaChromeAndListsShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(colors = palette.toColors()) {
        val colors = PersonaTheme.colors
        val avatarItems = remember(colors) {
            persistentListOf(
                PersonaAvatarClusterItem("a", colors.chartSeries[0]) {
                    PersonaText("A", style = PersonaTheme.typography.title)
                },
                PersonaAvatarClusterItem("b", colors.chartSeries[1]) {
                    PersonaText("R", style = PersonaTheme.typography.title)
                },
                PersonaAvatarClusterItem("c", colors.chartSeries[2]) {
                    PersonaText("Y", style = PersonaTheme.typography.title, color = colors.ink)
                },
            )
        }

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.NoirShards,
            topBar = { PersonaTopBar(title = "Activity") },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(PersonaTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(PersonaTheme.spacing.md),
            ) {
                PersonaAvatarCluster(items = avatarItems)

                PersonaSectionRibbon(
                    title = "Recent Activity",
                    style = PersonaSectionRibbonStyle.DarkBordered,
                )

                PersonaListPanel {
                    PersonaListRow(
                        title = "Groceries",
                        trailingValue = "$72.30",
                        trailingCaption = "Today",
                        onClick = {},
                        modifier = Modifier.personaConnectingSpine(
                            index = 0,
                            hasNext = true,
                            color = colors.ink.copy(alpha = 0.08f),
                        ),
                    )
                    PersonaSlantedDivider()
                    PersonaListRow(
                        title = "Transit Pass",
                        trailingValue = "$64.00",
                        trailingCaption = "Yesterday",
                        onClick = {},
                    )
                    PersonaSlantedDivider()
                    PersonaListRow(
                        title = "Dinner Out",
                        trailingValue = "$48.20",
                        trailingCaption = "Mon, Apr 21",
                        onClick = {},
                    )
                }
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaMoreScreenCrimsonPreview() {
    PersonaMoreScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun PersonaMoreScreenVelvetBluePreview() {
    PersonaMoreScreenShowcase(palette = PersonaPalettePreset.VelvetBlue)
}

@PersonaPreview
@Composable
private fun PersonaMoreScreenMidnightYellowPreview() {
    PersonaMoreScreenShowcase(palette = PersonaPalettePreset.MidnightYellow)
}

@PersonaDevicePreviews
@Composable
private fun PersonaMoreScreenDevicePreviews() {
    PersonaMoreScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun PersonaChromeAndListsPreview() {
    PersonaChromeAndListsShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
