package no.juleoelkalender.service

import no.juleoelkalender.model.CalendarToken
import no.juleoelkalender.model.UpdateCalendarTokenRequest
import java.util.UUID

interface CalendarTokenService : BaseService<UUID, CalendarToken> {
    fun update(id: UUID, request: UpdateCalendarTokenRequest): CalendarToken?
}
