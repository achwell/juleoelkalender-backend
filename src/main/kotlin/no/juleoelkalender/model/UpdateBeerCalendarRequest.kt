package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import java.util.UUID

@Schema(description = "Ølet, kalenderen og dagen for plasseringen.")
data class UpdateBeerCalendarRequest(
    val calendarId: UUID,
    val beerId: UUID,
    @field:Min(1) @field:Max(24) val day: Int
)
