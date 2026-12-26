package be.kichi.personaui.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import be.kichi.personaui.charts.gauge.PersonaDualTelemetryStrip
import be.kichi.personaui.components.badge.PersonaActionHintBar
import be.kichi.personaui.components.badge.PersonaKeycapPrompt
import be.kichi.personaui.components.badge.PersonaModifierChip
import be.kichi.personaui.components.badge.PersonaModifierDirection
import be.kichi.personaui.components.badge.PersonaStampBadge
import be.kichi.personaui.components.badge.PersonaStarburstBadge
import be.kichi.personaui.components.card.PersonaStatRowItem
import be.kichi.personaui.components.card.PersonaSteppedStatCard
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.command.PersonaCommandAction
import be.kichi.personaui.components.command.PersonaCommandLayout
import be.kichi.personaui.components.command.PersonaCommandMenu
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.overlay.PersonaCutInBanner
import be.kichi.personaui.components.overlay.PersonaImpactCallout
import be.kichi.personaui.components.overlay.PersonaPopupMenu
import be.kichi.personaui.components.overlay.PersonaPopupMenuItem
import be.kichi.personaui.components.overlay.PersonaSnackbarHost
import be.kichi.personaui.components.overlay.PersonaSnackbarTone
import be.kichi.personaui.components.overlay.rememberPersonaSnackbarHostState
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.texture.PersonaSplatterZone
import be.kichi.personaui.core.texture.personaInkSplatter
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch

private val InteractiveHubActions = persistentListOf(
    PersonaCommandAction(
        id = "persona",
        label = "PERSONA",
        subtitle = "Cast skill (-8 SP)",
        keycap = "△",
        highlightIndex = 4,
    ),
    PersonaCommandAction(
        id = "baton",
        label = "BATON PASS",
        subtitle = "Rank up & trigger Cut-In",
        keycap = "R2",
        highlightIndex = 7,
    ),
    PersonaCommandAction(
        id = "item",
        label = "ITEM",
        subtitle = "Restore +45 HP",
        keycap = "□",
        highlightIndex = 0,
    ),
    PersonaCommandAction(
        id = "guard",
        label = "GUARD",
        subtitle = "Recover +15 SP",
        keycap = "○",
        highlightIndex = 2,
    ),
    PersonaCommandAction(
        id = "attack",
        label = "ATTACK",
        subtitle = "Critical hit -> 1 MORE!",
        keycap = "✕",
        highlightIndex = 2,
    ),
)

private val InteractiveHubStats = persistentListOf(
    PersonaStatRowItem(label = "Melee Atk", value = "316"),
    PersonaStatRowItem(label = "Ranged Atk", value = "216×8"),
    PersonaStatRowItem(label = "Defense", value = "338", accentValue = true),
)

private fun PersonaModifierDirection.next(): PersonaModifierDirection = when (this) {
    PersonaModifierDirection.Up -> PersonaModifierDirection.Down
    PersonaModifierDirection.Down -> PersonaModifierDirection.Neutral
    PersonaModifierDirection.Neutral -> PersonaModifierDirection.Up
}

/**
 * Interactive P5R Battle & Status HUD sandbox connecting [PersonaCommandMenu],
 * [PersonaSteppedStatCard], live [PersonaDualTelemetryStrip] HP/SP meters, [PersonaStarburstBadge],
 * tappable [PersonaModifierChip]s, [PersonaCutInBanner], [PersonaImpactCallout], and
 * [PersonaActionHintBar].
 *
 * Adapts to a 2-pane battle HUD on expanded desktop/tablet viewports (`>= 720.dp`) while keeping
 * a compact stacked layout on phones.
 */
@Composable
public fun PersonaP5InteractiveHubScreen(
    palette: PersonaPalettePreset,
    onSelectPalette: (PersonaPalettePreset) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing
    val feedback = PersonaTheme.feedback
    val snackbarHostState = rememberPersonaSnackbarHostState()
    val scope = rememberCoroutineScope()
    val isExpanded = isExpandedViewport()

    var selectedCommandId by remember { mutableStateOf("persona") }
    var hp by remember { mutableIntStateOf(418) }
    var sp by remember { mutableIntStateOf(240) }
    var batonRank by remember { mutableIntStateOf(3) }
    var atkDir by remember { mutableStateOf(PersonaModifierDirection.Up) }
    var defDir by remember { mutableStateOf(PersonaModifierDirection.Down) }
    var agiDir by remember { mutableStateOf(PersonaModifierDirection.Up) }
    var showImpact by remember { mutableStateOf(false) }
    var showCutIn by remember { mutableStateOf(false) }
    var showPaletteMenu by remember { mutableStateOf(false) }

    val notify: (String, PersonaSnackbarTone) -> Unit = { msg, tone ->
        scope.launch { snackbarHostState.showSnackbar(message = msg, tone = tone) }
    }

    val handleCommandSelect: (PersonaCommandAction) -> Unit = { action ->
        selectedCommandId = action.id
        when (action.id) {
            "persona" -> {
                feedback.trigger(PersonaFeedbackEvent.Confirm)
                sp = (sp - 8).coerceAtLeast(0)
                notify("Cast Eigaon! SP is now $sp", PersonaSnackbarTone.Info)
            }

            "baton" -> {
                batonRank = (batonRank % 3) + 1
                showCutIn = true
            }

            "item" -> {
                feedback.trigger(PersonaFeedbackEvent.Confirm)
                hp = (hp + 45).coerceAtMost(593)
                notify("Used Bead! HP restored to $hp", PersonaSnackbarTone.Positive)
            }

            "guard" -> {
                feedback.trigger(PersonaFeedbackEvent.Select)
                sp = (sp + 15).coerceAtMost(359)
                notify("Guarding! Recovered SP to $sp", PersonaSnackbarTone.Info)
            }

            "attack" -> {
                showImpact = true
            }
        }
    }

    val handleReset: () -> Unit = {
        feedback.trigger(PersonaFeedbackEvent.Select)
        hp = 418
        sp = 240
        batonRank = 3
        showCutIn = false
        notify("HUD stats reset", PersonaSnackbarTone.Info)
    }

    Box(modifier = modifier.fillMaxSize()) {
        PersonaScaffold(
            backdropPreset = PersonaBackdropPreset.StarSpiral,
            backdropWatermark = "PHANTOM",
            topBar = {
                PersonaTopBar(
                    title = "P5R Hub",
                    navigationIcon = {
                        PersonaIconButton(
                            onClick = {
                                feedback.trigger(PersonaFeedbackEvent.Cancel)
                                onBackClick()
                            },
                            contentDescription = "Back",
                            style = PersonaIconButtonStyle.DarkPlate,
                        ) {
                            PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                        }
                    },
                    actions = {
                        Box {
                            PersonaIconButton(
                                onClick = {
                                    feedback.trigger(PersonaFeedbackEvent.Select)
                                    showPaletteMenu = true
                                },
                                contentDescription = "Switch palette",
                                style = PersonaIconButtonStyle.DarkPlate,
                            ) {
                                PersonaIcon(GalleryIcons.FilterSliders, contentDescription = null)
                            }
                            PersonaPopupMenu(
                                expanded = showPaletteMenu,
                                onDismissRequest = { showPaletteMenu = false },
                            ) {
                                PersonaPalettePreset.entries.forEach { preset ->
                                    PersonaPopupMenuItem(
                                        text = preset.name,
                                        selected = palette == preset,
                                        onClick = {
                                            feedback.trigger(PersonaFeedbackEvent.Confirm)
                                            onSelectPalette(preset)
                                            showPaletteMenu = false
                                        },
                                    )
                                }
                            }
                        }
                    },
                )
            },
            snackbarHost = { PersonaSnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .personaInkSplatter(
                        color = colors.surfacePaper.copy(alpha = 0.85f),
                        seed = 10,
                        count = 20,
                        zone = PersonaSplatterZone.Corners,
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (isExpanded) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 980.dp)
                            .fillMaxWidth()
                            .padding(horizontal = spacing.xl)
                            .padding(top = 44.dp, bottom = spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.lg),
                    ) {
                        if (showCutIn) {
                            PersonaCutInBanner(
                                visible = true,
                                headline = "SHOWTIME",
                                caption = "Baton Pass Rank $batonRank active! Tap to dismiss.",
                                portrait = { StylizedCatMascot() },
                                onDismiss = {
                                    feedback.trigger(PersonaFeedbackEvent.Cancel)
                                    showCutIn = false
                                },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xl),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1.05f),
                                verticalArrangement = Arrangement.spacedBy(spacing.md),
                            ) {
                                HubModifiersAndStampRow(
                                    atkDir = atkDir,
                                    defDir = defDir,
                                    agiDir = agiDir,
                                    onCycleAtk = {
                                        feedback.trigger(PersonaFeedbackEvent.Select)
                                        atkDir = atkDir.next()
                                    },
                                    onCycleDef = {
                                        feedback.trigger(PersonaFeedbackEvent.Select)
                                        defDir = defDir.next()
                                    },
                                    onCycleAgi = {
                                        feedback.trigger(PersonaFeedbackEvent.Select)
                                        agiDir = agiDir.next()
                                    },
                                )

                                HubCharacterTelemetryRow(
                                    hp = hp,
                                    sp = sp,
                                    batonRank = batonRank,
                                )

                                HubHintBar(
                                    onReset = handleReset,
                                    onToggleCutIn = { showCutIn = !showCutIn },
                                    onBack = {
                                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                                        onBackClick()
                                    },
                                    onTriggerImpact = { showImpact = true },
                                )
                            }

                            Box(
                                modifier = Modifier.weight(0.95f),
                                contentAlignment = Alignment.Center,
                            ) {
                                PersonaCommandMenu(
                                    actions = InteractiveHubActions,
                                    selectedId = selectedCommandId,
                                    onSelect = handleCommandSelect,
                                    layout = PersonaCommandLayout.StaggeredFan,
                                    secondarySlashColor = Color(0xFF00E5FF),
                                    maxItemWidth = 380.dp,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(spacing.md))
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.md, vertical = spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        HubModifiersAndStampRow(
                            atkDir = atkDir,
                            defDir = defDir,
                            agiDir = agiDir,
                            onCycleAtk = {
                                feedback.trigger(PersonaFeedbackEvent.Select)
                                atkDir = atkDir.next()
                            },
                            onCycleDef = {
                                feedback.trigger(PersonaFeedbackEvent.Select)
                                defDir = defDir.next()
                            },
                            onCycleAgi = {
                                feedback.trigger(PersonaFeedbackEvent.Select)
                                agiDir = agiDir.next()
                            },
                        )

                        HubCharacterTelemetryRow(
                            hp = hp,
                            sp = sp,
                            batonRank = batonRank,
                        )

                        if (showCutIn) {
                            PersonaCutInBanner(
                                visible = true,
                                headline = "SHOWTIME",
                                caption = "Baton Pass Rank $batonRank active! Tap to dismiss.",
                                portrait = { StylizedCatMascot() },
                                onDismiss = {
                                    feedback.trigger(PersonaFeedbackEvent.Cancel)
                                    showCutIn = false
                                },
                            )
                        }

                        PersonaCommandMenu(
                            actions = InteractiveHubActions,
                            selectedId = selectedCommandId,
                            onSelect = handleCommandSelect,
                            layout = PersonaCommandLayout.StaggeredFan,
                            secondarySlashColor = Color(0xFF00E5FF),
                        )

                        HubHintBar(
                            onReset = handleReset,
                            onToggleCutIn = { showCutIn = !showCutIn },
                            onBack = {
                                feedback.trigger(PersonaFeedbackEvent.Cancel)
                                onBackClick()
                            },
                            onTriggerImpact = { showImpact = true },
                        )

                        Spacer(modifier = Modifier.height(spacing.md))
                    }
                }
            }
        }

        if (showImpact) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                PersonaImpactCallout(
                    visible = true,
                    text = "1 MORE",
                    subtitle = "Critical Hit • Bonus Turn",
                    onDismiss = { showImpact = false },
                )
            }
        }
    }
}

@Composable
private fun HubModifiersAndStampRow(
    atkDir: PersonaModifierDirection,
    defDir: PersonaModifierDirection,
    agiDir: PersonaModifierDirection,
    onCycleAtk: () -> Unit,
    onCycleDef: () -> Unit,
    onCycleAgi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TappableModifierChip(code = "ATK", direction = atkDir, onTap = onCycleAtk)
            TappableModifierChip(code = "DEF", direction = defDir, onTap = onCycleDef)
            TappableModifierChip(code = "AGI", direction = agiDir, onTap = onCycleAgi)
        }
        PersonaStampBadge(
            text = "LEADER",
            stampColor = PersonaTheme.colors.accentPrimary,
        )
    }
}

@Composable
private fun HubCharacterTelemetryRow(
    hp: Int,
    sp: Int,
    batonRank: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PersonaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonaSteppedStatCard(
            title = "Ren",
            levelTag = "LV 98",
            subtitle = "NEXT 11417",
            rows = InteractiveHubStats,
            modifier = Modifier.weight(1f),
            footer = {
                PersonaDualTelemetryStrip(
                    primaryLabel = "HP",
                    primaryCurrent = hp,
                    primaryMax = 593,
                    secondaryLabel = "SP",
                    secondaryCurrent = sp,
                    secondaryMax = 359,
                    showMaximum = false,
                )
            },
        )

        PersonaStarburstBadge(
            topLabel = "BATON",
            value = "$batonRank",
            bottomLabel = if (batonRank >= 3) "MAX" else "RANK",
            size = 94.dp,
        )
    }
}

@Composable
private fun HubHintBar(
    onReset: () -> Unit,
    onToggleCutIn: () -> Unit,
    onBack: () -> Unit,
    onTriggerImpact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PersonaActionHintBar(modifier = modifier) {
        PersonaKeycapPrompt(keycap = "L1", label = "Reset", onClick = onReset)
        PersonaKeycapPrompt(keycap = "R1", label = "Cut-In", onClick = onToggleCutIn)
        PersonaKeycapPrompt(keycap = "○", label = "Back", onClick = onBack)
        PersonaKeycapPrompt(keycap = "✕", label = "1 MORE!", onClick = onTriggerImpact)
    }
}

@Composable
private fun TappableModifierChip(
    code: String,
    direction: PersonaModifierDirection,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onTap,
        ),
    ) {
        PersonaModifierChip(code = code, direction = direction)
    }
}

@PersonaPreview
@Composable
private fun PersonaP5InteractiveHubPreview() {
    PersonaTheme(reducedMotion = true) {
        PersonaP5InteractiveHubScreen(
            palette = PersonaPalettePreset.PhantomCrimson,
            onSelectPalette = {},
            onBackClick = {},
        )
    }
}
