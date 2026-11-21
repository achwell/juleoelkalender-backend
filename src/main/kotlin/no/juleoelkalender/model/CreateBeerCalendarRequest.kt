package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import java.util.UUID

@Schema(description = "Plasser et øl på en dag i en kalender.")
data class CreateBeerCalendarRequest(
    @field:Schema(description = "ID for kalenderen.")
    val calendarId: UUID,
    @field:Schema(description = "ID for ølet som skal plasseres.")
    val beerId: UUID,
    @field:Schema(description = "Luka i kalenderen.", example = "18")
    @field:Min(1) @field:Max(24) val day: Int
)
