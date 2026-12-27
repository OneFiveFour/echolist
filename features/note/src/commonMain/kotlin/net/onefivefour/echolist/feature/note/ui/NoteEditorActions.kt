package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_delete
import net.onefivefour.echolist.feature.note.resources.editor_edit
import net.onefivefour.echolist.feature.note.resources.editor_preview
import net.onefivefour.echolist.feature.note.resources.editor_save
import net.onefivefour.echolist.feature.note.resources.editor_saving
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NoteEditorActions(
    uiState: EditNoteUiState,
    isDesktop: Boolean,
    onPreview: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions
    val canChangeMode = !uiState.isSaving
    val canDelete = !uiState.isCreateMode && !uiState.isSaving

    val actions: @Composable RowScope.() -> Unit = {
        val buttonModifier = if (isDesktop) Modifier else Modifier.weight(1f)
        NoteActionButton(
            label = stringResource(Res.string.editor_delete),
            icon = Icons.Outlined.Delete,
            onClick = onDelete,
            isEnabled = canDelete,
            isDesktop = isDesktop,
            tone = NoteActionTone.Destructive,
            modifier = buttonModifier
        )
        if (!isDesktop) {
            NoteActionButton(
                label = stringResource(Res.string.editor_preview),
                icon = Icons.Outlined.Visibility,
                onClick = onPreview,
                isEnabled = canChangeMode,
                isDesktop = false,
                tone = NoteActionTone.Neutral,
                modifier = buttonModifier
            )
        }
        NoteActionButton(
            label = stringResource(if (uiState.isSaving) Res.string.editor_saving else Res.string.editor_save),
            icon = Icons.Outlined.Save,
            onClick = onSave,
            isEnabled = uiState.isSaveEnabled,
            isDesktop = isDesktop,
            tone = NoteActionTone.Filled,
            modifier = buttonModifier
        )
    }

    if (isDesktop) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoteEditorModePicker(canChangeMode, onPreview)
            Row(horizontalArrangement = Arrangement.spacedBy(dimensions.s), content = actions)
        }
    } else {
        Surface(
            modifier = modifier,
            color = EchoListTheme.materialColors.surface,
            shape = EchoListTheme.shapes.extraLarge,
            border = BorderStroke(dimensions.borderWidth, EchoListTheme.materialColors.outlineVariant),
            shadowElevation = dimensions.m
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(dimensions.xs),
                horizontalArrangement = Arrangement.spacedBy(dimensions.xs),
                content = actions
            )
        }
    }
}

@Composable
private fun NoteEditorModePicker(canChangeMode: Boolean, onPreview: () -> Unit) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    Surface(
        color = colors.surface,
        shape = EchoListTheme.shapes.large,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(dimensions.xs).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.xs)
        ) {
            NoteModeTab(
                label = stringResource(Res.string.editor_edit),
                icon = Icons.Outlined.Edit,
                isSelected = true,
                isEnabled = true,
                onClick = {}
            )
            NoteModeTab(
                label = stringResource(Res.string.editor_preview),
                icon = Icons.Outlined.Visibility,
                isSelected = false,
                isEnabled = canChangeMode,
                onClick = onPreview
            )
        }
    }
}

@Composable
private fun NoteModeTab(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val noteColor = EchoListTheme.echoListColorScheme.noteColor
    val tint = when {
        isSelected -> noteButtonForeground()
        isEnabled -> colors.onSurfaceVariant
        else -> colors.onSurfaceVariant.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier.heightIn(min = dimensions.iconSmall)
            .clip(EchoListTheme.shapes.medium)
            .background(if (isSelected) noteColor else Color.Transparent)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.Tab, onClick = onClick)
            .padding(horizontal = dimensions.xl),
        horizontalArrangement = Arrangement.spacedBy(dimensions.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(dimensions.l), tint = tint)
        Text(label, style = EchoListTheme.typography.labelMedium, color = tint)
    }
}

internal enum class NoteActionTone { Neutral, Destructive, Filled }

@Composable
internal fun NoteActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    isEnabled: Boolean,
    isDesktop: Boolean,
    tone: NoteActionTone,
    modifier: Modifier = Modifier,
    hasBorder: Boolean = isDesktop && tone == NoteActionTone.Destructive
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val containerColor = when {
        tone == NoteActionTone.Filled && isEnabled -> EchoListTheme.echoListColorScheme.noteColor
        tone == NoteActionTone.Filled -> colors.surfaceVariant
        isDesktop -> colors.surface
        else -> Color.Transparent
    }
    val contentColor = when {
        !isEnabled -> colors.onSurfaceVariant.copy(alpha = 0.55f)
        tone == NoteActionTone.Filled -> noteButtonForeground()
        tone == NoteActionTone.Destructive -> colors.error
        else -> colors.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        enabled = isEnabled,
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = EchoListTheme.shapes.large,
        border = if (hasBorder) {
            BorderStroke(dimensions.borderWidth, colors.outlineVariant)
        } else {
            null
        }
    ) {
        if (isDesktop) {
            Row(
                modifier = Modifier.heightIn(min = dimensions.iconMedium + dimensions.xs)
                    .padding(horizontal = dimensions.l),
                horizontalArrangement = Arrangement.spacedBy(dimensions.s),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(dimensions.l + dimensions.xxs))
                Text(label, style = EchoListTheme.typography.labelMedium)
            }
        } else {
            Column(
                modifier = Modifier.heightIn(min = dimensions.buttonMinHeight + dimensions.xs),
                verticalArrangement = Arrangement.spacedBy(dimensions.xxs, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(dimensions.xl))
                Text(label, style = EchoListTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun noteButtonForeground(): Color =
    if (EchoListTheme.isDarkTheme) EchoListTheme.materialColors.background else EchoListTheme.materialColors.surface
