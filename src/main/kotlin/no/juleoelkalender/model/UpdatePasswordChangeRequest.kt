package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Felt som kan endres på en passordbytteforespørsel.")
data class UpdatePasswordChangeRequest(
    @field:NotBlank @field:Size(max = 255) val token: String,
    @field:Email @field:NotBlank @field:Size(max = 255) val email: String
)
