package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
internal fun TaskCompletionCheckbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    isSubTask: Boolean
) {
    val shape = when {
        isSubTask -> RoundedCornerShape(EchoListTheme.dimensions.xs + EchoListTheme.dimensions.xxs)
        else -> EchoListTheme.shapes.small
    }
    val size = when {
        isSubTask -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xxs
        else -> EchoListTheme.dimensions.xl + EchoListTheme.dimensions.xxs
    }

    Box(
        modifier = Modifier.size(if (isSubTask) EchoListTheme.dimensions.xxl else EchoListTheme.dimensions.iconSmall)
            .toggleable(value = isChecked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(size)
                .background(if (isChecked) EchoListTheme.echoListColorScheme.taskColor else Color.Transparent, shape)
                .border(EchoListTheme.dimensions.borderWidth, if (isChecked) EchoListTheme.echoListColorScheme.taskColor else EchoListTheme.materialColors.outline, shape),
            contentAlignment = Alignment.Center
        ) {
            if (isChecked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(if (isSubTask) EchoListTheme.dimensions.m else EchoListTheme.dimensions.l),
                    tint = when {
                        EchoListTheme.isDarkTheme -> EchoListTheme.materialColors.onPrimary
                        else -> EchoListTheme.materialColors.surface
                    }
                )
            }
        }
    }
}
