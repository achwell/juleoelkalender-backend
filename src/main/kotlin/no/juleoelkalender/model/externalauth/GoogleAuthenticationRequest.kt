package no.juleoelkalender.model.externalauth

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Autentiserings- og brukeropplysninger fra Google.")
data class GoogleAuthenticationRequest(
    @field:NotBlank var credential: String,
    @field:Email @field:NotBlank @field:Size(max = 255) var email: String,
    var familyName: String,
    var givenName: String,
    @field:Schema(description = "Adresse til brukerens profilbilde.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    var picture: String?
)
