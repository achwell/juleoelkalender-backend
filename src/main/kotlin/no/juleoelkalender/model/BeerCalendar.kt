package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.util.UUID

@Schema(name = "BeerCalendar", description = "Kobling mellom et øl og en dag i en kalender.")
data class BeerCalendar(
    @field:NotNull var id: UUID,
    @field:Schema(description = "Kalenderdagen ølet er plassert på.", example = "24")
    @field:Min(1) @field:Max(24) var day: Int,
    @field:Schema(implementation = Beer::class)
    @field:NotNull var beer: Beer,
    @field:Schema(implementation = Calendar::class)
    @field:NotNull var calendar: Calendar
)
