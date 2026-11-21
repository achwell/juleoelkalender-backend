package no.juleoelkalender.controller

import jakarta.validation.Valid
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.model.CalendarToken
import no.juleoelkalender.model.UpdateCalendarTokenRequest
import no.juleoelkalender.service.CalendarTokenService
import org.springframework.http.HttpStatus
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
@RequestMapping("/api/v1/admin/calendartoken")
class CalendarTokenController(private val calendarTokenService: CalendarTokenService) {
    @get:PreAuthorize("hasAuthority('calendartoken:read')")
    @get:GetMapping
    val calendarTokens: ResponseEntity<Set<CalendarToken>>
        get() = ResponseEntity.ok(calendarTokenService.all)

    @GetMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('calendartoken:read')")
    fun getCalendarTokenById(@PathVariable id: UUID): ResponseEntity<CalendarToken> {
        val calendarToken = calendarTokenService.getById(id)
            ?: throw NotFoundException("CalendarToken with id $id not found")
        return ResponseEntity.ok(calendarToken)
    }

    @PostMapping
    @PreAuthorize("hasAuthority('calendartoken:create')")
    @Throws(URISyntaxException::class)
    @ResponseStatus(HttpStatus.CREATED)
    fun createCalendarToken(@Valid @RequestBody calendarToken: CalendarToken): ResponseEntity<CalendarToken> {
        return ResponseEntity.created(URI("/admin/calendartoken")).body(calendarTokenService.create(calendarToken))
    }

    @PutMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('calendartoken:update')")
    fun updateCalendarToken(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateCalendarTokenRequest
    ): ResponseEntity<CalendarToken> {
        if (request.id != null && id != request.id) {
            return ResponseEntity.badRequest().build()
        }
        val updated = calendarTokenService.update(id, request)
            ?: throw NotFoundException("CalendarToken with id $id not found")
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('calendartoken:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCalendarToken(@PathVariable id: UUID): ResponseEntity<Void> {
        calendarTokenService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
