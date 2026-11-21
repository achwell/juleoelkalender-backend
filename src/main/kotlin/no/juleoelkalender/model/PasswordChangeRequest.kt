package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.ZonedDateTime
import java.util.UUID

@Schema(name = "PasswordChangeRequest", description = "En forespørsel om å endre passord.")
data class PasswordChangeRequest(
    @field:NotNull var id: UUID,
    @field:NotBlank @field:Size(max = 255) var token: String,
    @field:Email @field:NotBlank @field:Size(max = 255) var email: String,
    @field:NotNull var created: ZonedDateTime
)
