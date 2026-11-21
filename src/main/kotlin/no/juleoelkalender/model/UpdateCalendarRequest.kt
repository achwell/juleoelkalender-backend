package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

@Schema(description = "Felt som kan endres på en kalender.")
data class UpdateCalendarRequest(
    @field:NotBlank @field:Size(max = 255) val name: String,
    @field:Positive val year: Int,
    val published: Boolean,
    val archived: Boolean
)
