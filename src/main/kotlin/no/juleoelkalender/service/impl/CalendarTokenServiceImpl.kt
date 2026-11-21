package no.juleoelkalender.service.impl

import no.juleoelkalender.entity.CalendarTokenEntity
import no.juleoelkalender.exception.ConflictException
import no.juleoelkalender.mappers.CalendarTokenMapper
import no.juleoelkalender.model.CalendarToken
import no.juleoelkalender.model.UpdateCalendarTokenRequest
import no.juleoelkalender.repository.CalendarTokenRepository
import no.juleoelkalender.service.CalendarTokenService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CalendarTokenServiceImpl(private val calendarTokenRepository: CalendarTokenRepository, mapper: CalendarTokenMapper) : BaseServiceImpl<UUID, CalendarToken, CalendarTokenEntity>(
    calendarTokenRepository, mapper
), CalendarTokenService {
    override fun preCreate(model: CalendarToken): CalendarTokenEntity =
        mapper.modelToEntity(model).apply { id = null }

    @Transactional
    override fun update(id: UUID, model: CalendarToken): CalendarToken? {
        calendarTokenRepository.lockActiveTokens()
        return super.update(id, model)
    }

    @Transactional
    override fun delete(id: UUID): Boolean {
        calendarTokenRepository.lockActiveTokens()
        return super.delete(id)
    }

    @Transactional
    override fun update(id: UUID, request: UpdateCalendarTokenRequest): CalendarToken? {
        calendarTokenRepository.lockActiveTokens()
        return updateEntity(id) { applyUpdate(request, it) }
    }

    override fun mapModelToEntity(model: CalendarToken, entity: CalendarTokenEntity) =
        applyUpdate(UpdateCalendarTokenRequest(model.token, model.name, model.active), entity)

    private fun applyUpdate(model: UpdateCalendarTokenRequest, entity: CalendarTokenEntity) {
        if (entity.active && !model.active && calendarTokenRepository.countByActiveTrueAndIdNot(requireNotNull(entity.id)) < 1) {
            throw ConflictException("Kan ikke deaktivere siste aktive CalendarToken")
        }
        entity.token = model.token
        entity.name = model.name
        entity.active = model.active
    }

    @Throws(RuntimeException::class)
    override fun preDelete(id: UUID) {
        val count = calendarTokenRepository.countByActiveTrueAndIdNot(id)
        if (count < 1) {
            throw ConflictException("Kan ikke slette siste aktive CalendarToken")
        }
        super.preDelete(id)
    }
}
