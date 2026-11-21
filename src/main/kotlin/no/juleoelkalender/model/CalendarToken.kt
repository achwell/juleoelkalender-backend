package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(name = "CalendarToken", description = "Et tilgangstoken til en kalendergruppe.")
data class CalendarToken(
    val id: UUID,
    @field:NotBlank @field:Size(max = 255) var token: String,
    @field:NotBlank @field:Size(max = 255) var name: String,
    @field:NotNull var active: Boolean
)
