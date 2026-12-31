package no.juleoelkalender.service

import no.juleoelkalender.model.Calendar
import no.juleoelkalender.model.CalendarWithBeer
import no.juleoelkalender.model.UpdateCalendarRequest
import java.util.UUID

interface CalendarService : BaseService<UUID, Calendar> {
    fun update(id: UUID, request: UpdateCalendarRequest): Calendar?

    fun countActiveCalendarsForYear(year: Int): Long
    fun getCalendarWithBeers(calendarId: UUID): Set<CalendarWithBeer>
}
