package be.kichi.personaui.gallery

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import be.kichi.personaui.components.command.PersonaCommandAction
import be.kichi.personaui.components.command.PersonaCommandLayout
import be.kichi.personaui.components.command.PersonaCommandMenu
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.texture.PersonaSplatterZone
import be.kichi.personaui.core.texture.personaInkSplatter
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.persistentListOf

private val BattleCommandActions = persistentListOf(
    PersonaCommandAction(
        id = "persona",
        label = "PERSONA",
        subtitle = "Use a Skill",
        keycap = "△",
        highlightIndex = 4,
    ),
    PersonaCommandAction(
        id = "baton",
        label = "BATON PASS",
        subtitle = "Give Turn to Someone",
        keycap = "R2",
        highlightIndex = 7,
    ),
    PersonaCommandAction(
        id = "item",
        label = "ITEM",
        subtitle = "Use an Item",
        keycap = "□",
        highlightIndex = 0,
    ),
    PersonaCommandAction(
        id = "guard",
        label = "GUARD",
        subtitle = "Defend Yourself",
        keycap = "○",
        highlightIndex = 2,
    ),
    PersonaCommandAction(
        id = "attack",
        label = "ATTACK",
        subtitle = "Use Melee Weapon",
        keycap = "✕",
        highlightIndex = 2,
    ),
)

private val RenStatusRows = persistentListOf(
    PersonaStatRowItem(label = "Melee Atk", value = "316"),
    PersonaStatRowItem(label = "Ranged Atk", value = "216×8"),
    PersonaStatRowItem(label = "Defense", value = "338", accentValue = true),
)

/**
 * Visual showcase assembling the P5R Status HUD, [PersonaCommandMenu],
 * [PersonaStampBadge], [PersonaStarburstBadge], [PersonaModifierChip], [PersonaSteppedStatCard],
 * [PersonaDualTelemetryStrip], and [PersonaActionHintBar].
 */
@Composable
public fun PersonaP5HudShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    reducedMotion: Boolean = false,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = reducedMotion,
    ) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing
        var selectedCommandId by remember { mutableStateOf("persona") }

        PersonaBackdrop(
            preset = PersonaBackdropPreset.StarSpiral,
            watermarkText = "PHANTOM",
            watermarkAlpha = 0.18f,
            watermarkColor = colors.accentPrimary,
            modifier = modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .personaInkSplatter(
                        color = colors.surfacePaper.copy(alpha = 0.85f),
                        seed = 8,
                        count = 20,
                        zone = PersonaSplatterZone.Corners,
                    )
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.md, vertical = spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                // Row 1: Buff/Debuff Modifier Chips + Rubber Stamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PersonaModifierChip(code = "ATK", direction = PersonaModifierDirection.Up)
                        PersonaModifierChip(code = "DEF", direction = PersonaModifierDirection.Down)
                        PersonaModifierChip(code = "AGI", direction = PersonaModifierDirection.Down)
                    }
                    PersonaStampBadge(
                        text = "LEADER",
                        stampColor = colors.accentPrimary,
                    )
                }

                // Row 2: Stepped Status Panel with Neon HP/SP Telemetry + Starburst Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaSteppedStatCard(
                        title = "Ren",
                        levelTag = "LV 98",
                        subtitle = "NEXT 11417",
                        rows = RenStatusRows,
                        modifier = Modifier.weight(1f),
                        footer = {
                            PersonaDualTelemetryStrip(
                                primaryLabel = "HP",
                                primaryCurrent = 68,
                                primaryMax = 593,
                                secondaryLabel = "SP",
                                secondaryCurrent = 30,
                                secondaryMax = 359,
                                showMaximum = false,
                            )
                        },
                    )

                    PersonaStarburstBadge(
                        topLabel = "BATON",
                        value = "3",
                        bottomLabel = "MAX",
                        size = 94.dp,
                    )
                }

                // Row 3: Iconic Fan-Out P5 Battle Command Menu
                PersonaCommandMenu(
                    actions = BattleCommandActions,
                    selectedId = selectedCommandId,
                    onSelect = { selectedCommandId = it.id },
                    layout = PersonaCommandLayout.StaggeredFan,
                    secondarySlashColor = Color(0xFF00E5FF),
                )

                // Row 4: Sticker-Outlined Action Hint Bar
                PersonaActionHintBar {
                    PersonaKeycapPrompt(keycap = "L1", label = "Analyze", onClick = {})
                    PersonaKeycapPrompt(keycap = "R1", label = "Assist", onClick = {})
                    PersonaKeycapPrompt(keycap = "○", label = "Back", onClick = {})
                    PersonaKeycapPrompt(keycap = "✕", label = "Confirm", onClick = {})
                }

                Spacer(modifier = Modifier.height(spacing.sm))
                }
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaP5HudCrimsonPreview() {
    PersonaP5HudShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun PersonaP5HudMidnightYellowPreview() {
    PersonaP5HudShowcase(palette = PersonaPalettePreset.MidnightYellow)
}

@PersonaDevicePreviews
@Composable
private fun PersonaP5HudDevicePreviews() {
    PersonaP5HudShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
