package be.kichi.personaui.components.overlay

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import be.kichi.personaui.core.motion.personaDualAxisPop
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Anchored angled dropdown menu wrapped in a layered asymmetric polygon frame (inspired by
 * `persona-im`'s `SeasonMenu.kt`) with focusable Escape/outside-tap dismissal.
 */
@Composable
public fun PersonaPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopStart,
    offset: IntOffset = IntOffset(0, 0),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return

    val colors = PersonaTheme.colors

    Popup(
        alignment = alignment,
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        PersonaSurface(
            modifier = modifier
                .widthIn(min = 168.dp, max = 280.dp)
                .personaDualAxisPop(visible = true),
            shape = SlantedCutoutShape(PersonaCutouts.TaperedRight),
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = PersonaBorderStyle.Layered(
                outerColor = colors.ink,
                outerInsets = PaddingValues(start = 6.dp, top = 4.dp, end = 4.dp, bottom = 6.dp),
            ),
            shadow = PersonaShadowSpec.Standard,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

/**
 * Action row inside [PersonaPopupMenu] with guaranteed `>= 48.dp` accessible height.
 */
@Composable
public fun PersonaPopupMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val textColor = when {
        !enabled -> colors.onPaperMuted
        selected -> colors.accentPrimary
        else -> colors.ink
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(10.dp))
        }
        PersonaText(
            text = text,
            style = PersonaTheme.typography.title,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
