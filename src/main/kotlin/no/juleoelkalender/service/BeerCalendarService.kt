package no.juleoelkalender.service

import no.juleoelkalender.model.BeerCalendar
import no.juleoelkalender.model.CreateBeerCalendarRequest
import no.juleoelkalender.model.Direction
import no.juleoelkalender.model.UpdateBeerCalendarRequest
import java.util.UUID

interface BeerCalendarService : BaseService<UUID, BeerCalendar> {
    fun update(id: UUID, request: UpdateBeerCalendarRequest): BeerCalendar?

    fun create(request: CreateBeerCalendarRequest): BeerCalendar

    fun moveBeerCalendar(calendarId: UUID, day: Int, direction: Direction)
}
