package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Informasjon som brukes til å registrere en bruker.")
data class RegisterRequest(
    @field:NotBlank @field:Size(max = 255) val calendarToken: String,
    @field:NotBlank @field:Size(max = 255) val firstName: String,
    @field:Schema(description = "Brukerens mellomnavn.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 255) val middleName: String?,
    @field:NotBlank @field:Size(max = 255) val lastName: String,
    @field:Schema(description = "Brukerens e-postadresse.", example = "bruker@example.com")
    @field:Email @field:NotBlank @field:Size(max = 255) val email: String,
    @field:NotBlank val password: String,
    @field:Schema(description = "Brukerens område.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 255) val area: String?
)
