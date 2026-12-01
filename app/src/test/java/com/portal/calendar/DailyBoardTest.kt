package com.portal.calendar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DailyBoardTest {
    @Test
    fun selectsEventsOverlappingTheLocalDayAcrossDaylightSaving() {
        val zone = ZoneId.of("America/New_York")
        val date = LocalDate.of(2026, 3, 8)
        fun time(day: LocalDate, hour: Int) = day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()
        val midnight = time(date, 0)
        val nextMidnight = time(date.plusDays(1), 0)
        fun event(start: Long, end: Long, title: String, allDay: Boolean = false) =
            EventInstance(start, end, allDay, title, null, "Inbox", 0)

        val endsAtMidnight = event(time(date.minusDays(1), 23), midnight, "Yesterday")
        val spansMidnight = event(time(date.minusDays(1), 23), time(date, 1), "Overnight")
        val allDay = event(midnight, nextMidnight, "All day", allDay = true)
        val instant = event(time(date, 23), time(date, 23), "Late assignment")
        val tomorrow = event(nextMidnight, nextMidnight, "Tomorrow")

        assertEquals(listOf(spansMidnight, allDay, instant), DailyBoard.eventsOn(
            listOf(endsAtMidnight, spansMidnight, allDay, instant, tomorrow), date, zone))
    }
}
