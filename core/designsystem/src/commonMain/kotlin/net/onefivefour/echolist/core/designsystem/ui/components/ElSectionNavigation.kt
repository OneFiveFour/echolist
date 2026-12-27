package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.onefivefour.echolist.core.designsystem.resources.Res
import net.onefivefour.echolist.core.designsystem.resources.ic_browse
import net.onefivefour.echolist.core.designsystem.resources.ic_due
import net.onefivefour.echolist.core.designsystem.resources.ic_remind
import net.onefivefour.echolist.core.designsystem.resources.nav_browse
import net.onefivefour.echolist.core.designsystem.resources.nav_due
import net.onefivefour.echolist.core.designsystem.resources.nav_remind
import net.onefivefour.echolist.core.designsystem.resources.nav_reminders
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import org.jetbrains.compose.resources.stringResource

enum class ElSection { Browse, Due, Reminders }

@Composable
fun ElSectionNavigation(
    isDesktop: Boolean,
    selectedSection: ElSection,
    navToBrowse: () -> Unit,
    navToDue: () -> Unit,
    navToReminders: () -> Unit,
    modifier: Modifier = Modifier,
    enabledReminderCount: Int? = null,
    desktopFooter: @Composable () -> Unit = {},
    phoneAction: (@Composable () -> Unit)? = null,
    desktopBottom: (@Composable () -> Unit)? = null
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    val tabs: @Composable (Modifier) -> Unit = { tabModifier ->
        ElNavigationButton(
            label = stringResource(Res.string.nav_browse),
            icon = Res.drawable.ic_browse,
            isSelected = selectedSection == ElSection.Browse,
            isDesktop = isDesktop,
            onClick = navToBrowse,
            modifier = tabModifier
        )
        ElNavigationButton(
            label = stringResource(Res.string.nav_due),
            icon = Res.drawable.ic_due,
            isSelected = selectedSection == ElSection.Due,
            isDesktop = isDesktop,
            onClick = navToDue,
            modifier = tabModifier
        )
        ElNavigationButton(
            label = stringResource(if (isDesktop) Res.string.nav_reminders else Res.string.nav_remind),
            icon = Res.drawable.ic_remind,
            isSelected = selectedSection == ElSection.Reminders,
            isDesktop = isDesktop,
            onClick = navToReminders,
            modifier = tabModifier,
            badgeCount = enabledReminderCount
        )
    }

    if (isDesktop) {
        Row {
            Surface(
                modifier = modifier.width(264.dp).fillMaxHeight(),
                color = colors.surface
            ) {
                Column(Modifier.padding(horizontal = dimensions.xl, vertical = dimensions.xxl)) {
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                    ) {
                        Spacer(Modifier.height(dimensions.xxl))
                        Column(
                            modifier = Modifier.selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(dimensions.xs)
                        ) {
                            tabs(Modifier)
                        }
                        desktopFooter()
                    }
                    desktopBottom?.invoke()
                }
            }
            Box(
                Modifier.width(dimensions.borderWidth).fillMaxHeight()
                    .background(colors.outlineVariant)
            )
        }
    } else {
        Surface(
            modifier = modifier.padding(start = dimensions.m, end = dimensions.m, bottom = dimensions.m),
            shape = EchoListTheme.shapes.extraLarge,
            color = colors.surface,
            shadowElevation = dimensions.l,
            border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(dimensions.s).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensions.xs)
            ) {
                tabs(Modifier.weight(1f))
                phoneAction?.invoke()
            }
        }
    }
}
