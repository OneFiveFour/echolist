package net.onefivefour.echolist.feature.browser.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewComponentLightDark
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import net.onefivefour.echolist.core.designsystem.resources.Res as DesignRes
import net.onefivefour.echolist.feature.browser.resources.Res
import net.onefivefour.echolist.core.designsystem.resources.ic_folder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

private const val DRAFT_BACKGROUND_ALPHA = 0.7f

@Composable
internal fun BrowserItemCard(
    title: String,
    icon: DrawableResource,
    accent: Color,
    isFolder: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleContent: (@Composable () -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {

    // Content may grow with font scale, while each item type keeps a consistent minimum.
    val minimumHeight = when {
        isFolder -> EchoListTheme.dimensions.iconMedium + EchoListTheme.dimensions.m * 2
        else -> EchoListTheme.dimensions.xxxl * 2
    }

    val sizeModifier = Modifier
        .height(IntrinsicSize.Min)
        .heightIn(min = minimumHeight)

    val clickModifier = when {
        onClick == null -> Modifier
        onLongClick != null -> Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel
        )

        else -> Modifier.clickable(onClick = onClick)
    }

    val testTag = when {
        titleContent != null -> "browser-folder-draft"
        isFolder -> "browser-folder"
        else -> "browser-file"
    }

    val isDraftItem = onClick == null
    val backgroundAlpha = when {
        isDraftItem -> DRAFT_BACKGROUND_ALPHA
        else -> 1f
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .then(sizeModifier)
            .testTag(testTag),
        shape = EchoListTheme.shapes.large,
        border = BorderStroke(
            width = EchoListTheme.dimensions.borderWidth,
            color = EchoListTheme.materialColors.outlineVariant
        ),
        color = Color.Transparent
    ) {
        Box {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(accent)
            )

            Row(
                Modifier
                    .fillMaxSize()
                    .padding(start = EchoListTheme.dimensions.xs)
                    .clip(EchoListTheme.shapes.large)
                    .background(EchoListTheme.materialColors.surface.copy(alpha = backgroundAlpha))
                    .padding(EchoListTheme.dimensions.m),
                verticalAlignment = when {
                    isFolder -> Alignment.CenterVertically
                    else -> Alignment.Top
                },
                horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m)
            ) {
                ElIconContainer(
                    accentColor = accent,
                    modifier = Modifier.size(EchoListTheme.dimensions.iconMedium).clip(EchoListTheme.shapes.medium),
                    backgroundAlpha = 0.12f
                ) {
                    Icon(
                        painter = painterResource(resource = icon),
                        contentDescription = null,
                        modifier = Modifier.size(EchoListTheme.dimensions.xl)
                    )
                }

                Column(Modifier.weight(1f)) {
                    if (titleContent != null) {
                        titleContent()
                    } else {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = EchoListTheme.typography.titleSmall,
                            color = EchoListTheme.materialColors.onSurface
                        )
                    }

                    content()
                }
            }
        }
    }
}

@PreviewComponentLightDark
@Composable
private fun BrowserItemCardPreview() {
    EchoListTheme(modifier = Modifier) {
        BrowserItemCard(
            title = "Design",
            icon = DesignRes.drawable.ic_folder,
            accent = EchoListTheme.echoListColorScheme.folderColor,
            isFolder = true,
            onClick = {}
        ) {
            Text(
                text = "3 items",
                color = EchoListTheme.echoListColorScheme.folderColor
            )
        }
    }
}

@PreviewComponentLightDark
@Composable
private fun BrowserItemCardDraftPreview() {
    EchoListTheme(modifier = Modifier) {
        BrowserItemCard(
            title = "Design",
            icon = DesignRes.drawable.ic_folder,
            accent = EchoListTheme.echoListColorScheme.folderColor,
            isFolder = true,
            onClick = null
        ) {
            Text(
                text = "3 items",
                color = EchoListTheme.echoListColorScheme.folderColor
            )
        }
    }
}