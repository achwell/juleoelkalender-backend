package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Felt som kan endres på en ølstil.")
data class UpdateBeerStyleRequest(@field:NotBlank @field:Size(max = 255) val name: String)
