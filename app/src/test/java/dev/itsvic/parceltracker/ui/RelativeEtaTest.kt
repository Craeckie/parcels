package dev.itsvic.parceltracker.ui

import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class RelativeEtaTest {
  // Saturday 2026-12-05
  private val today = LocalDate.of(2026, 12, 5)

  private val labels =
      RelativeEtaLabels(
          today = "Today",
          tomorrow = "Tomorrow",
          inDays = { "In $it days" },
          onWeekday = { "On $it" },
          absoluteDate = { it.toString() },
          locale = Locale.ENGLISH,
      )

  private fun eta(offset: Long) = relativeEta(today.plusDays(offset), today, labels)

  @Test
  fun singleDates() {
    assertEquals("Today", eta(0))
    assertEquals("Tomorrow", eta(1))
    assertEquals("In 2 days", eta(2))
    assertEquals("On Tuesday", eta(3))
    assertEquals("On Friday", eta(6))
    assertEquals("2026-12-12", eta(7))
    assertEquals("2026-12-04", eta(-1))
  }

  @Test
  fun germanWeekday() {
    val de =
        RelativeEtaLabels(
            "Heute", "Morgen", { "In $it Tagen" }, { "Am $it" }, { "x" }, Locale.GERMAN)
    assertEquals("Am Dienstag", relativeEta(today.plusDays(3), today, de))
  }

  @Test
  fun ranges() {
    fun r(a: Long, b: Long) = relativeEtaRange(today.plusDays(a), today.plusDays(b), today, labels)
    assertEquals("Tomorrow – In 2 days", r(1, 2))
    assertEquals("Tomorrow – On Tuesday", r(1, 3))
    assertEquals("Tomorrow", r(1, 1))
    assertEquals("2026-12-06 – 2026-12-12", r(1, 7))
    assertEquals("2026-12-04 – 2026-12-06", r(-1, 1))
  }
}
