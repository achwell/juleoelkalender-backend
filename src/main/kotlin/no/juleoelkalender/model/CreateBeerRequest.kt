package no.juleoelkalender.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.time.ZonedDateTime
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Opplysninger for å opprette et øl.")
data class CreateBeerRequest(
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
    val brewer: UserWithoutChildren,
    val createdDate: ZonedDateTime,
    @field:Schema(description = "Ønsket kalenderdag.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Min(1) @field:Max(24) val desiredDate: Int?
) {
    fun toBeer() = Beer(
        UUID(0, 0), name, style, description, abv, ibu, ebc, recipe, untapped,
        brewedDate, bottleDate, archived, brewer, emptySet(), createdDate, desiredDate
    )
}
