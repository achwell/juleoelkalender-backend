package no.juleoelkalender.model

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.time.ZonedDateTime
import java.util.UUID

@Schema(description = "En brukers anmeldelse av et øl i en kalender.")
data class Review(
    @field:Schema(description = "Identifikator for anmeldelsen.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    var id: UUID?,
    @field:PositiveOrZero @field:DecimalMax("5") var ratingLabel: Double,
    @field:PositiveOrZero @field:DecimalMax("3") var ratingLooks: Double,
    @field:PositiveOrZero @field:DecimalMax("12") var ratingSmell: Double,
    @field:PositiveOrZero @field:DecimalMax("20") var ratingTaste: Double,
    @field:PositiveOrZero @field:DecimalMax("5") var ratingFeel: Double,
    @field:PositiveOrZero @field:DecimalMax("10") var ratingOverall: Double,
    @field:Schema(description = "Fritekst om ølet.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 255) var comment: String?,
    @field:NotNull var createdAt: ZonedDateTime,
    @field:NotNull var beer: Beer,
    @field:NotNull var calendar: Calendar,
    @field:NotNull var user: UserWithoutChildren
) {

    fun updateRatings(review: Review) {
        this.ratingLabel = review.ratingLabel
        this.ratingLooks = review.ratingLooks
        this.ratingSmell = review.ratingSmell
        this.ratingTaste = review.ratingTaste
        this.ratingFeel = review.ratingFeel
        this.ratingOverall = review.ratingOverall
    }
}
