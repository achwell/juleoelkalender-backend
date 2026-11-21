package no.juleoelkalender.service.impl

import no.juleoelkalender.entity.BeerCalendarEntity
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.mappers.BeerCalendarMapper
import no.juleoelkalender.model.BeerCalendar
import no.juleoelkalender.model.CreateBeerCalendarRequest
import no.juleoelkalender.model.Direction
import no.juleoelkalender.model.UpdateBeerCalendarRequest
import no.juleoelkalender.repository.BeerCalendarRepository
import no.juleoelkalender.repository.BeerRepository
import no.juleoelkalender.repository.CalendarRepository
import no.juleoelkalender.service.BeerCalendarService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class BeerCalendarServiceImpl(
    private val beerCalendarRepository: BeerCalendarRepository, private val beerRepository: BeerRepository,
    private val calendarRepository: CalendarRepository, mapper: BeerCalendarMapper
) : BaseServiceImpl<UUID, BeerCalendar, BeerCalendarEntity>(beerCalendarRepository, mapper), BeerCalendarService {

    @Transactional
    override fun create(request: CreateBeerCalendarRequest): BeerCalendar =
        mapper.entityToModel(repository.save(newPlacement(request.calendarId, request.beerId, request.day)))

    override fun preCreate(model: BeerCalendar): BeerCalendarEntity =
        newPlacement(requireNotNull(model.calendar.id), model.beer.id, model.day)

    private fun newPlacement(calendarId: UUID, beerId: UUID, day: Int) = BeerCalendarEntity(
        null, day, beerRepository.getReferenceById(beerId), calendarRepository.getReferenceById(calendarId)
    )

    @Transactional
    override fun update(id: UUID, request: UpdateBeerCalendarRequest): BeerCalendar? =
        updateEntity(id) { applyUpdate(request, it) }

    override fun mapModelToEntity(model: BeerCalendar, entity: BeerCalendarEntity) =
        applyUpdate(UpdateBeerCalendarRequest(requireNotNull(model.calendar.id), model.beer.id, model.day), entity)

    private fun applyUpdate(model: UpdateBeerCalendarRequest, entity: BeerCalendarEntity) {
        entity.calendar = calendarRepository.getReferenceById(model.calendarId)
        entity.beer = beerRepository.getReferenceById(model.beerId)
        entity.day = model.day
    }

    @Transactional
    override fun moveBeerCalendar(calendarId: UUID, day: Int, direction: Direction) {
        val source = beerCalendarRepository.findByDayAndCalendar_Id(day, calendarId)
            ?: throw NotFoundException("BeerCalendar with id $day not found")
        val targetDay = when (direction) {
            Direction.UP -> if (day > 1) day - 1 else return
            Direction.DOWN -> if (day < 24) day + 1 else return
        }
        val target = beerCalendarRepository.findByDayAndCalendar_Id(targetDay, calendarId)
        if (target != null) {
            // Park the source outside the public day range until the target has moved.
            source.day = 0
            repository.flush()
            target.day = day
            repository.flush()
        }
        source.day = targetDay
        repository.save(source)
    }
}
