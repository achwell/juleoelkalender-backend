package no.juleoelkalender.controller

import jakarta.validation.Valid
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.model.BeerStyle
import no.juleoelkalender.model.UpdateBeerStyleRequest
import no.juleoelkalender.service.BeerStyleService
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
@RequestMapping("/api/v1/beerstyle")
class BeerStyleController(private val beerStyleService: BeerStyleService) {

    @get:PreAuthorize("isAuthenticated()")
    @get:GetMapping
    val beerStyles: ResponseEntity<Set<BeerStyle>>
        get() = ResponseEntity.ok(beerStyleService.all)

    @GetMapping(path = ["/{id}"])
    @PreAuthorize("isAuthenticated()")
    fun getBeerStyleById(@PathVariable id: UUID): ResponseEntity<BeerStyle> {
        val beerStyle = beerStyleService.getById(id)
            ?: throw NotFoundException("BeerStyle with id $id not found")
        return ResponseEntity.ok(beerStyle)
    }

    @PostMapping
    @PreAuthorize("hasAuthority('beerstyle:create')")
    @Throws(URISyntaxException::class)
    @ResponseStatus(HttpStatus.CREATED)
    fun createBeerStyle(@Valid @RequestBody beerStyle: BeerStyle): ResponseEntity<BeerStyle> {
        return ResponseEntity.created(URI("/beers")).body(beerStyleService.create(beerStyle))
    }

    @PutMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('beerstyle:update')")
    fun updateBeerStyle(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateBeerStyleRequest
    ): ResponseEntity<BeerStyle> {
        val updated = beerStyleService.update(id, request)
            ?: throw NotFoundException("BeerStyle with id $id not found")
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('beerstyle:delete')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteBeerStyle(@PathVariable id: UUID): ResponseEntity<Void> {
        beerStyleService.delete(id)
        return ResponseEntity.noContent().build()
    }
}