package no.juleoelkalender.service

import no.juleoelkalender.model.BeerStyle
import no.juleoelkalender.model.UpdateBeerStyleRequest
import java.util.UUID

interface BeerStyleService : BaseService<UUID, BeerStyle> {
    fun update(id: UUID, request: UpdateBeerStyleRequest): BeerStyle?
}
