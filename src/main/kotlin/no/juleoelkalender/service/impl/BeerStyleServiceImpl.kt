package no.juleoelkalender.service.impl

import no.juleoelkalender.entity.BeerStyleEntity
import no.juleoelkalender.mappers.BeerStyleMapper
import no.juleoelkalender.model.BeerStyle
import no.juleoelkalender.model.UpdateBeerStyleRequest
import no.juleoelkalender.repository.BeerStyleRepository
import no.juleoelkalender.service.BeerStyleService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class BeerStyleServiceImpl(repository: BeerStyleRepository, mapper: BeerStyleMapper) : BaseServiceImpl<UUID, BeerStyle, BeerStyleEntity>(repository, mapper), BeerStyleService {
    override fun preCreate(model: BeerStyle): BeerStyleEntity =
        mapper.modelToEntity(model).apply { id = null }

    @Transactional
    override fun update(id: UUID, request: UpdateBeerStyleRequest): BeerStyle? =
        updateEntity(id) { applyUpdate(request, it) }

    override fun mapModelToEntity(model: BeerStyle, entity: BeerStyleEntity) =
        applyUpdate(UpdateBeerStyleRequest(model.name), entity)

    private fun applyUpdate(model: UpdateBeerStyleRequest, entity: BeerStyleEntity) {
        entity.name = model.name
    }
}