package no.juleoelkalender.model.externalauth

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Brukeropplysninger fra Facebook.")
data class FacebookAuthenticationRequest(
    @field:NotBlank var id: String,
    var firstName: String,
    @field:Schema(description = "Brukerens mellomnavn.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    var middleName: String?,
    var lastName: String,
    @field:Email @field:NotBlank @field:Size(max = 255) var email: String,
    @field:Schema(description = "Brukerens profilbilde.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    var picture: FacebookPicture?
)
