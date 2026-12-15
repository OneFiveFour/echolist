package net.onefivefour.echolist.core.designsystem.ui.components

internal actual fun formatRelativeDueDate(value: RelativeDueDate, localeTag: String): String =
    formatRelativeTime(value.signedAmount, value.unit.name.lowercase(), localeTag, value.shouldUseNamedDay)

private fun formatRelativeTime(amount: Int, unit: String, localeTag: String, shouldUseNamedDay: Boolean): String =
    js("new Intl.RelativeTimeFormat(localeTag, {numeric: shouldUseNamedDay ? 'auto' : 'always'}).format(amount, unit)")