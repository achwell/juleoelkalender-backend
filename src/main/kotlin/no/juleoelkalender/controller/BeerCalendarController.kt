package no.juleoelkalender.controller

import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.model.BeerCalendar
import no.juleoelkalender.model.CreateBeerCalendarRequest
import no.juleoelkalender.model.Direction
import no.juleoelkalender.model.UpdateBeerCalendarRequest
import no.juleoelkalender.service.BeerCalendarService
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
@RequestMapping("/api/v1/beercalendar")
class BeerCalendarController(private val beerCalendarService: BeerCalendarService) {
    @get:PreAuthorize("hasAuthority('beercalendar:read')")
    @get:GetMapping
    val beerCalendars: ResponseEntity<Set<BeerCalendar>>
        get() = ResponseEntity.ok(beerCalendarService.all)

    @GetMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('beercalendar:read')")
    fun getBeerCalendarById(@PathVariable id: UUID): ResponseEntity<BeerCalendar> {
        val beerCalendar = beerCalendarService.getById(id)
            ?: throw NotFoundException("BeerCalendar with id $id not found")
        return ResponseEntity.ok(beerCalendar)
    }

    @PostMapping
    @PreAuthorize("hasAuthority('beercalendar:create')")
    @ResponseStatus(HttpStatus.CREATED)
    @Throws(URISyntaxException::class)
    @ApiResponse(responseCode = "201", description = "Ølet er plassert.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Ugyldig plasseringsforespørsel.", content = [Content()])
    @ApiResponse(responseCode = "409", description = "Kalenderluka er allerede opptatt.", content = [Content()])
    fun createBeerCalendar(@Valid @RequestBody request: CreateBeerCalendarRequest): ResponseEntity<BeerCalendar> {
        val placement = beerCalendarService.create(request)
        return ResponseEntity.created(URI("/api/v1/beercalendar/${placement.id}")).body(placement)
    }

    @PostMapping(path = ["/move/{calendarId}/{day}/{direction}"])
    @PreAuthorize("hasAuthority('beercalendar:update')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ApiResponse(responseCode = "204", description = "Ølet er flyttet.", content = [Content()])
    @ApiResponse(responseCode = "400", description = "Ugyldig dag eller retning.", content = [Content()])
    @ApiResponse(responseCode = "404", description = "Fant ingen plassering på dagen.", content = [Content()])
    @ApiResponse(responseCode = "409", description = "Kalenderluka er allerede opptatt.", content = [Content()])
    fun moveBeerCalendar(
        @PathVariable calendarId: UUID,
        @PathVariable @Min(1) @Max(24) day: Int, @PathVariable direction: Direction
    ): ResponseEntity<Void> {
        beerCalendarService.moveBeerCalendar(calendarId, day, direction)
        return ResponseEntity.noContent().build()
    }

    @PutMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('beercalendar:update')")
    @ApiResponse(responseCode = "200", description = "Plasseringen er oppdatert.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Ugyldig plasseringsforespørsel.", content = [Content()])
    @ApiResponse(responseCode = "404", description = "Fant ikke plasseringen.", content = [Content()])
    @ApiResponse(responseCode = "409", description = "Kalenderluka er allerede opptatt.", content = [Content()])
    fun updateBeerCalendar(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateBeerCalendarRequest
    ): ResponseEntity<BeerCalendar> {
        val updated = beerCalendarService.update(id, request)
            ?: throw NotFoundException("BeerCalendar with id $id not found")
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('beercalendar:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteBeerCalendar(@PathVariable id: UUID): ResponseEntity<Void> {
        beerCalendarService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
