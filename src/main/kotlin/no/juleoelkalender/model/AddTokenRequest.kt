package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(name = "AddTokenRequest", description = "Forespørsel om å legge til et kalendertoken for en bruker.")
data class AddTokenRequest(
    @field:Email @field:NotBlank @field:Size(max = 255) var email: String,
    @field:NotBlank @field:Size(max = 255) var token: String
)
