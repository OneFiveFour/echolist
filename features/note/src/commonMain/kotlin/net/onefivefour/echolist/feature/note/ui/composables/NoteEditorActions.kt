package net.onefivefour.echolist.feature.note.ui.composables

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
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_delete
import net.onefivefour.echolist.feature.note.resources.editor_edit
import net.onefivefour.echolist.feature.note.resources.editor_preview
import net.onefivefour.echolist.feature.note.resources.editor_save
import net.onefivefour.echolist.feature.note.resources.editor_saving
import net.onefivefour.echolist.feature.note.ui.EditNoteUiState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NoteEditorActions(
    uiState: EditNoteUiState,
    onPreview: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canChangeMode = !uiState.isSaving

    val canDelete = !uiState.isCreateMode && !uiState.isSaving

    val actions: @Composable RowScope.() -> Unit = {

        val buttonModifier = when {
            EchoListTheme.isDesktop -> Modifier
            else -> Modifier.weight(1f)
        }

        NoteActionButton(
            label = stringResource(Res.string.editor_delete),
            icon = Icons.Outlined.Delete,
            onClick = onDelete,
            isEnabled = canDelete,
            tone = NoteActionTone.Destructive,
            modifier = buttonModifier
        )

        if (!EchoListTheme.isDesktop) {
            NoteActionButton(
                label = stringResource(Res.string.editor_preview),
                icon = Icons.Outlined.Visibility,
                onClick = onPreview,
                isEnabled = canChangeMode,
                tone = NoteActionTone.Neutral,
                modifier = buttonModifier
            )
        }

        NoteActionButton(
            label = stringResource(if (uiState.isSaving) Res.string.editor_saving else Res.string.editor_save),
            icon = Icons.Outlined.Save,
            onClick = onSave,
            isEnabled = uiState.isSaveEnabled,
            tone = NoteActionTone.Filled,
            modifier = buttonModifier
        )
    }

    if (EchoListTheme.isDesktop) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoteEditorModePicker(canChangeMode, onPreview)
            Row(horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s), content = actions)
        }
    } else {
        ElCard(modifier = modifier, shadowElevation = EchoListTheme.dimensions.m) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(EchoListTheme.dimensions.xs),
                horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs),
                content = actions
            )
        }
    }
}

@Composable
private fun NoteEditorModePicker(canChangeMode: Boolean, onPreview: () -> Unit) {

    Surface(
        color = EchoListTheme.materialColors.surface,
        shape = EchoListTheme.shapes.large,
        border = BorderStroke(EchoListTheme.dimensions.borderWidth, EchoListTheme.materialColors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(EchoListTheme.dimensions.xs).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)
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
    val tint = when {
        isSelected -> noteButtonForeground()
        isEnabled -> EchoListTheme.materialColors.onSurfaceVariant
        else -> EchoListTheme.materialColors.onSurfaceVariant.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier.heightIn(min = EchoListTheme.dimensions.iconSmall)
            .clip(EchoListTheme.shapes.medium)
            .background(if (isSelected) EchoListTheme.echoListColorScheme.noteColor else Color.Transparent)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.Tab, onClick = onClick)
            .padding(horizontal = EchoListTheme.dimensions.xl),
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(EchoListTheme.dimensions.l), tint = tint)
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
    tone: NoteActionTone,
    modifier: Modifier = Modifier,
    hasBorder: Boolean = EchoListTheme.isDesktop && tone == NoteActionTone.Destructive
) {
    val containerColor = when {
        tone == NoteActionTone.Filled && isEnabled -> EchoListTheme.echoListColorScheme.noteColor
        tone == NoteActionTone.Filled -> EchoListTheme.materialColors.surfaceVariant
        EchoListTheme.isDesktop -> EchoListTheme.materialColors.surface
        else -> Color.Transparent
    }
    val contentColor = when {
        !isEnabled -> EchoListTheme.materialColors.onSurfaceVariant.copy(alpha = 0.55f)
        tone == NoteActionTone.Filled -> noteButtonForeground()
        tone == NoteActionTone.Destructive -> EchoListTheme.materialColors.error
        else -> EchoListTheme.materialColors.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        enabled = isEnabled,
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = EchoListTheme.shapes.large,
        border = if (hasBorder) {
            BorderStroke(EchoListTheme.dimensions.borderWidth, EchoListTheme.materialColors.outlineVariant)
        } else {
            null
        }
    ) {
        if (EchoListTheme.isDesktop) {
            Row(
                modifier = Modifier.heightIn(min = EchoListTheme.dimensions.iconMedium + EchoListTheme.dimensions.xs)
                    .padding(horizontal = EchoListTheme.dimensions.l),
                horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(EchoListTheme.dimensions.l + EchoListTheme.dimensions.xxs))
                Text(label, style = EchoListTheme.typography.labelMedium)
            }
        } else {
            Column(
                modifier = Modifier.heightIn(min = EchoListTheme.dimensions.buttonMinHeight + EchoListTheme.dimensions.xs),
                verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xxs, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(EchoListTheme.dimensions.xl))
                Text(label, style = EchoListTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun noteButtonForeground(): Color =
    if (EchoListTheme.isDarkTheme) EchoListTheme.materialColors.background else EchoListTheme.materialColors.surface
