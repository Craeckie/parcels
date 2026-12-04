// SPDX-License-Identifier: GPL-3.0-or-later
package dev.itsvic.parceltracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.itsvic.parceltracker.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Localised pieces of a relative ETA, kept apart from `Resources` so the logic is unit-testable.
 */
class RelativeEtaLabels(
    val today: String,
    val tomorrow: String,
    val inDays: (Int) -> String,
    val onWeekday: (String) -> String,
    val absoluteDate: (LocalDate) -> String,
    val locale: Locale,
)

private fun isRelative(date: LocalDate, today: LocalDate): Boolean {
  val days = ChronoUnit.DAYS.between(today, date)
  return days in 0..6
}

private fun relative(date: LocalDate, today: LocalDate, l: RelativeEtaLabels): String =
    when (val days = ChronoUnit.DAYS.between(today, date).toInt()) {
      0 -> l.today
      1 -> l.tomorrow
      2 -> l.inDays(days)
      else -> l.onWeekday(weekdayName(date.dayOfWeek, l.locale))
    }

private fun weekdayName(day: DayOfWeek, locale: Locale) = day.getDisplayName(TextStyle.FULL, locale)

/** "Today", "Tomorrow", "In 2 days", "On Monday" (3–6 days ahead); the plain date otherwise. */
fun relativeEta(date: LocalDate, today: LocalDate, l: RelativeEtaLabels): String =
    if (isRelative(date, today)) relative(date, today, l) else l.absoluteDate(date)

/**
 * Like [relativeEta] for a from–to window. If either end is not relative (past or a week or more
 * away) the whole range is shown as dates, so it never mixes the two styles.
 */
fun relativeEtaRange(
    from: LocalDate,
    to: LocalDate,
    today: LocalDate,
    l: RelativeEtaLabels
): String {
  if (from == to) return relativeEta(from, today, l)
  return if (isRelative(from, today) && isRelative(to, today))
      "${relative(from, today, l)} – ${relative(to, today, l)}"
  else "${l.absoluteDate(from)} – ${l.absoluteDate(to)}"
}

/** [RelativeEtaLabels] backed by the app's string resources and the current locale. */
@Composable
fun rememberRelativeEtaLabels(): RelativeEtaLabels {
  val res = LocalContext.current.resources
  val locale = res.configuration.locales[0]
  val fmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
  return RelativeEtaLabels(
      today = res.getString(R.string.eta_today),
      tomorrow = res.getString(R.string.eta_tomorrow),
      inDays = { res.getQuantityString(R.plurals.eta_in_days, it, it) },
      onWeekday = { res.getString(R.string.eta_on_weekday, it) },
      absoluteDate = { it.format(fmt) },
      locale = locale,
  )
}
