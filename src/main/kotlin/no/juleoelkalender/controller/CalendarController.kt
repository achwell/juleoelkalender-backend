package no.juleoelkalender.controller

import jakarta.validation.Valid
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.model.Calendar
import no.juleoelkalender.model.CalendarWithBeer
import no.juleoelkalender.model.UpdateCalendarRequest
import no.juleoelkalender.service.CalendarService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.net.URISyntaxException
import java.util.UUID

@RestController
@RequestMapping("/api/v1/calendar")
class CalendarController(private val calendarService: CalendarService) {
    @get:PreAuthorize("hasAuthority('calendar:read')")
    @get:GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    val calendars: ResponseEntity<Set<Calendar>>
        get() = ResponseEntity.ok(calendarService.all)

    @GetMapping(path = ["/{id}"], produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAuthority('calendar:read')")
    fun getCalendarById(@PathVariable id: UUID): ResponseEntity<Calendar> {
        val calendar = calendarService.getById(id)
            ?: throw NotFoundException("Calendar with id $id not found")
        return ResponseEntity.ok(calendar)
    }

    @GetMapping(path = ["/beer/{calendarId}"], produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAuthority('calendar:read')")
    fun getCalendarWithBeers(
        @PathVariable calendarId: UUID
    ): ResponseEntity<Set<CalendarWithBeer>> {
        return ResponseEntity.ok(calendarService.getCalendarWithBeers(calendarId))
    }

    @PostMapping(consumes = [MediaType.APPLICATION_JSON_VALUE], produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAuthority('calendar:create')")
    @Throws(URISyntaxException::class)
    @ResponseStatus(HttpStatus.CREATED)
    fun createCalendar(@Valid @RequestBody calendar: Calendar): ResponseEntity<Calendar> {
        return ResponseEntity.created(URI("/calendar")).body(calendarService.create(calendar))
    }

    @PutMapping(path = ["/{id}"], consumes = [MediaType.APPLICATION_JSON_VALUE], produces = [MediaType.APPLICATION_JSON_VALUE])
    @PreAuthorize("hasAuthority('calendar:update')")
    fun updateCalendar(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateCalendarRequest
    ): ResponseEntity<Calendar> {
        val updated = calendarService.update(id, request)
            ?: throw NotFoundException("Calendar with id $id not found")
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('calendar:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCalendar(@PathVariable id: UUID): ResponseEntity<Void> {
        calendarService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
