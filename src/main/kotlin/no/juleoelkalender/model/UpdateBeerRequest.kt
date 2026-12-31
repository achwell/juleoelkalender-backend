package no.juleoelkalender.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.time.ZonedDateTime

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Felt som kan endres på et øl.")
data class UpdateBeerRequest(
    @field:NotBlank @field:Size(max = 255) val name: String,
    @field:NotBlank @field:Size(max = 255) val style: String,
    @field:Schema(description = "Beskrivelse av ølet.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 255) val description: String?,
    @field:PositiveOrZero val abv: Double,
    @field:PositiveOrZero val ibu: Double,
    @field:PositiveOrZero val ebc: Double,
    @field:Schema(description = "Oppskrift på ølet.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 255) val recipe: String?,
    @field:Schema(description = "Referanse til ølet på Untappd.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 255) val untapped: String?,
    val brewedDate: ZonedDateTime,
    val bottleDate: ZonedDateTime,
    val archived: Boolean,
    @field:Schema(description = "Ønsket kalenderdag.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Min(1) @field:Max(24) val desiredDate: Int?
) {
    companion object {
        fun from(beer: Beer) = UpdateBeerRequest(
            beer.name, beer.style, beer.description, beer.abv, beer.ibu, beer.ebc,
            beer.recipe, beer.untapped, beer.brewedDate, beer.bottleDate, beer.archived, beer.desiredDate
        )
    }
}
