package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "Felt som kan endres på et kalendertoken.")
data class UpdateCalendarTokenRequest(
    @field:NotBlank @field:Size(max = 255) val token: String,
    @field:NotBlank @field:Size(max = 255) val name: String,
    val active: Boolean,
    @field:Schema(hidden = true) val id: UUID? = null
)
