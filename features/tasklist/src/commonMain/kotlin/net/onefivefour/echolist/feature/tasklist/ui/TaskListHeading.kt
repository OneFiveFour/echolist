package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import net.onefivefour.echolist.core.designsystem.ui.components.ElCountBadge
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
    onNext: () -> Unit,
    onFocusLost: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)
        ) {
            val location = parentDir.trim('/').substringAfterLast('/')
                .ifBlank { stringResource(Res.string.editor_home) }
            Text(location, style = EchoListTheme.typography.labelSmall, color = EchoListTheme.materialColors.onSurfaceVariant)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(EchoListTheme.dimensions.m),
                tint = EchoListTheme.materialColors.onSurfaceVariant
            )
            Text(
                text = stringResource(Res.string.editor_task_list),
                style = EchoListTheme.typography.labelSmall,
                color = EchoListTheme.materialColors.onSurfaceVariant
            )
        }
        val titleStyle = when {
            EchoListTheme.isDesktop -> EchoListTheme.typography.displaySmall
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
            placeholder = { Text(titleLabel, style = titleStyle, color = EchoListTheme.materialColors.outline) }
        )
    }
}

@Composable
internal fun TaskListSectionHeading(taskCount: Int, isAutoDelete: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.editor_tasks),
            style = EchoListTheme.typography.titleSmall,
            color = EchoListTheme.materialColors.onBackground
        )
        ElCountBadge(count = taskCount, accentColor = EchoListTheme.echoListColorScheme.taskColor)
        if (!isAutoDelete) {
            Text(
                text = stringResource(Res.string.editor_completed_tasks_stay),
                modifier = Modifier.weight(1f),
                style = EchoListTheme.typography.labelSmall,
                textAlign = TextAlign.End,
                color = EchoListTheme.materialColors.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun TaskListProgress(completedCount: Int, taskCount: Int) {
    val ratio = if (taskCount == 0) 0f else completedCount.toFloat() / taskCount
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = EchoListTheme.dimensions.m),
        verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s)
    ) {
        Text(
            text = stringResource(Res.string.editor_complete_percentage, (ratio * 100).roundToInt()),
            style = EchoListTheme.typography.titleLarge,
            color = EchoListTheme.echoListColorScheme.taskColor
        )
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier.fillMaxWidth().height(EchoListTheme.dimensions.xs),
            color = EchoListTheme.echoListColorScheme.taskColor,
            trackColor = EchoListTheme.materialColors.surfaceVariant,
            gapSize = EchoListTheme.dimensions.xxs,
            drawStopIndicator = {}
        )
        Text(
            text = stringResource(Res.string.editor_complete_count, completedCount, taskCount),
            style = EchoListTheme.typography.labelSmall,
            color = EchoListTheme.materialColors.onSurfaceVariant
        )
    }
}
