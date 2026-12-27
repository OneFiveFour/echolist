package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import net.onefivefour.echolist.core.designsystem.ui.components.EditTitle
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasklist.resources.Res
import net.onefivefour.echolist.feature.tasklist.resources.editor_complete_count
import net.onefivefour.echolist.feature.tasklist.resources.editor_complete_percentage
import net.onefivefour.echolist.feature.tasklist.resources.editor_completed_tasks_stay
import net.onefivefour.echolist.feature.tasklist.resources.editor_home
import net.onefivefour.echolist.feature.tasklist.resources.editor_list_title
import net.onefivefour.echolist.feature.tasklist.resources.editor_task_list
import net.onefivefour.echolist.feature.tasklist.resources.editor_tasks
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
internal fun TaskListHeading(
    uiState: EditTaskListUiState,
    parentDir: String,
    isDesktop: Boolean,
    onNext: () -> Unit,
    onFocusLost: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    Column(modifier, verticalArrangement = Arrangement.spacedBy(dimensions.xs)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.xs)
        ) {
            val location = parentDir.trim('/').substringAfterLast('/')
                .ifBlank { stringResource(Res.string.editor_home) }
            Text(location, style = EchoListTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(dimensions.m),
                tint = colors.onSurfaceVariant
            )
            Text(
                text = stringResource(Res.string.editor_task_list),
                style = EchoListTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
        val titleStyle = when {
            isDesktop -> EchoListTheme.typography.displaySmall
            else -> EchoListTheme.typography.headlineSmall
        }
        val titleLabel = stringResource(Res.string.editor_list_title)
        EditTitle(
            textFieldState = uiState.titleState,
            requestFocus = uiState.isCreateMode,
            onNext = onNext,
            onFocusLost = onFocusLost,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = titleLabel },
            textStyle = titleStyle,
            placeholder = { Text(titleLabel, style = titleStyle, color = colors.outline) }
        )
    }
}

@Composable
internal fun TaskListSectionHeading(taskCount: Int, isAutoDelete: Boolean, modifier: Modifier = Modifier) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensions.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.editor_tasks),
            style = EchoListTheme.typography.titleSmall,
            color = colors.onBackground
        )
        Box(
            modifier = Modifier.sizeIn(minWidth = dimensions.xl, minHeight = dimensions.xl)
                .background(taskColor.copy(alpha = 0.13f), CircleShape)
                .padding(horizontal = dimensions.xs),
            contentAlignment = Alignment.Center
        ) {
            Text(taskCount.toString(), style = EchoListTheme.typography.labelSmall, color = taskColor)
        }
        if (!isAutoDelete) {
            Text(
                text = stringResource(Res.string.editor_completed_tasks_stay),
                modifier = Modifier.weight(1f),
                style = EchoListTheme.typography.labelSmall,
                textAlign = TextAlign.End,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun TaskListProgress(completedCount: Int, taskCount: Int) {
    val ratio = if (taskCount == 0) 0f else completedCount.toFloat() / taskCount
    val color = EchoListTheme.echoListColorScheme.taskColor
    val dimensions = EchoListTheme.dimensions
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = dimensions.m),
        verticalArrangement = Arrangement.spacedBy(dimensions.s)
    ) {
        Text(
            text = stringResource(Res.string.editor_complete_percentage, (ratio * 100).roundToInt()),
            style = EchoListTheme.typography.titleLarge,
            color = color
        )
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier.fillMaxWidth().height(dimensions.xs),
            color = color,
            trackColor = EchoListTheme.materialColors.surfaceVariant,
            gapSize = dimensions.xxs,
            drawStopIndicator = {}
        )
        Text(
            text = stringResource(Res.string.editor_complete_count, completedCount, taskCount),
            style = EchoListTheme.typography.labelSmall,
            color = EchoListTheme.materialColors.onSurfaceVariant
        )
    }
}
