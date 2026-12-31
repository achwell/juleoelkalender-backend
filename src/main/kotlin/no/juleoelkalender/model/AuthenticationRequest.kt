package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(name = "AuthenticationRequest", description = "Innloggingsinformasjon med e-postadresse og passord.")
data class AuthenticationRequest(
    @field:Email @field:NotBlank @field:Size(max = 255) var email: String,
    @field:NotBlank var password: String
)
