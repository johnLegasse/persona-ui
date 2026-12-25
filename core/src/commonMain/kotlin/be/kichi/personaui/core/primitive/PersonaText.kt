package be.kichi.personaui.core.primitive

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import be.kichi.personaui.core.theme.LocalPersonaContentColor
import be.kichi.personaui.core.theme.LocalPersonaTextStyle

private const val TabularFiguresFeature: String = "tnum"

/**
 * Foundation-only text primitive reading [LocalPersonaTextStyle] and [LocalPersonaContentColor].
 */
@Composable
public fun PersonaText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalPersonaTextStyle.current,
    tabularNumbers: Boolean = false,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    autoSize: TextAutoSize? = null,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val resolvedColor = color.takeOrElse {
        style.color.takeOrElse { LocalPersonaContentColor.current }
    }
    val mergedStyle = resolvePersonaTextStyle(
        baseStyle = style,
        resolvedColor = resolvedColor,
        textAlign = textAlign,
        tabularNumbers = tabularNumbers,
    )

    BasicText(
        text = text,
        modifier = modifier,
        style = mergedStyle,
        onTextLayout = onTextLayout,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        autoSize = autoSize,
    )
}

/**
 * [AnnotatedString] overload of [PersonaText].
 */
@Composable
public fun PersonaText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalPersonaTextStyle.current,
    tabularNumbers: Boolean = false,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    autoSize: TextAutoSize? = null,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val resolvedColor = color.takeOrElse {
        style.color.takeOrElse { LocalPersonaContentColor.current }
    }
    val mergedStyle = resolvePersonaTextStyle(
        baseStyle = style,
        resolvedColor = resolvedColor,
        textAlign = textAlign,
        tabularNumbers = tabularNumbers,
    )

    BasicText(
        text = text,
        modifier = modifier,
        style = mergedStyle,
        onTextLayout = onTextLayout,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        autoSize = autoSize,
    )
}

private fun resolvePersonaTextStyle(
    baseStyle: TextStyle,
    resolvedColor: Color,
    textAlign: TextAlign?,
    tabularNumbers: Boolean,
): TextStyle {
    val needsTabular = tabularNumbers && baseStyle.fontFeatureSettings != TabularFiguresFeature
    val needsAlign = textAlign != null && textAlign != baseStyle.textAlign
    if (resolvedColor == baseStyle.color && !needsAlign && !needsTabular) {
        return baseStyle
    }
    return baseStyle.merge(
        color = resolvedColor,
        textAlign = textAlign ?: TextAlign.Unspecified,
        fontFeatureSettings = if (tabularNumbers) TabularFiguresFeature else baseStyle.fontFeatureSettings,
    )
}
