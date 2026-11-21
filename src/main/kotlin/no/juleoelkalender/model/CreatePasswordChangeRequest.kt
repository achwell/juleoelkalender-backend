package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.ZonedDateTime
import java.util.UUID

@Schema(description = "Opplysninger for å be om passordbytte.")
data class CreatePasswordChangeRequest(
    @field:NotBlank @field:Size(max = 255) val token: String,
    @field:Email @field:NotBlank @field:Size(max = 255) val email: String
) {
    fun toPasswordChangeRequest() = PasswordChangeRequest(UUID(0, 0), token, email, ZonedDateTime.now())
}
