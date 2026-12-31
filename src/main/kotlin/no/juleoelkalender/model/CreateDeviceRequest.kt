package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "Opplysninger for å registrere en enhet.")
data class CreateDeviceRequest(
    @field:Size(max = 255) val mobileVendor: String,
    @field:Size(max = 255) val mobileModel: String,
    val isMobile: Boolean,
    @field:Size(max = 255) val osName: String,
    @field:Size(max = 255) val osVersion: String,
    @field:Size(max = 255) val browserName: String,
    @field:Size(max = 255) val browserVersion: String,
    val user: UserWithoutChildren
) {
    fun toDevice() = Device(UUID(0, 0), mobileVendor, mobileModel, isMobile, osName, osVersion, browserName, browserVersion, user)
}
