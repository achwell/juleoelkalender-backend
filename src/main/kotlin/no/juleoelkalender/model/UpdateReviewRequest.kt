package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size

@Schema(description = "Poeng og kommentar for en anmeldelse.")
data class UpdateReviewRequest(
    @field:PositiveOrZero @field:DecimalMax("5") val ratingLabel: Double,
    @field:PositiveOrZero @field:DecimalMax("3") val ratingLooks: Double,
    @field:PositiveOrZero @field:DecimalMax("12") val ratingSmell: Double,
    @field:PositiveOrZero @field:DecimalMax("20") val ratingTaste: Double,
    @field:PositiveOrZero @field:DecimalMax("5") val ratingFeel: Double,
    @field:PositiveOrZero @field:DecimalMax("10") val ratingOverall: Double,
    @field:Size(max = 255) val comment: String?
)
