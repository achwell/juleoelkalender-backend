package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Redigerbare brukeropplysninger. Rolle, låsestatus og kalendertilgang krever administrativ tillatelse.")
data class UpdateUserRequest(
    @field:NotBlank @field:Size(max = 255) val firstName: String,
    @field:Size(max = 255) val middleName: String?,
    @field:NotBlank @field:Size(max = 255) val lastName: String,
    @field:Email @field:NotBlank @field:Size(max = 255) val email: String,
    @field:Size(max = 255) val area: String?,
    @field:Schema(accessMode = Schema.AccessMode.WRITE_ONLY, format = "password")
    val password: String? = null,
    val role: RoleInput? = null,
    val locked: Boolean? = null,
    @field:Valid val calendarToken: Set<CalendarTokenInput>? = null
) {
    data class RoleInput(val name: RoleName)
    data class CalendarTokenInput(@field:NotBlank @field:Size(max = 255) val token: String)
}
