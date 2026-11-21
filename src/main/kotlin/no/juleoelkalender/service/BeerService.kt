package no.juleoelkalender.service

import no.juleoelkalender.model.Beer
import no.juleoelkalender.model.BeerWithCalendarAndDay
import no.juleoelkalender.model.BeerWithCalendarDayAndReview
import no.juleoelkalender.model.UpdateBeerRequest
import java.time.LocalDate
import java.util.UUID

interface BeerService : BaseService<UUID, Beer> {
    fun update(id: UUID, request: UpdateBeerRequest): Beer?

    fun getBeersWithReviewByCalendarAndUser(calendarId: UUID, userId: UUID?): Set<BeerWithCalendarDayAndReview>

    fun getBeersWithCalendar(calendarId: UUID?, email: String?): Set<BeerWithCalendarAndDay>

    fun getBeersWithCalendarXlsx(calendarId: UUID?, email: String?, locale: String): ByteArray

    fun getBeersWithCalendarAndReviewByDate(date: LocalDate): Set<BeerWithCalendarDayAndReview>

    fun countActiveBeers(): Long

    fun getNewestActiveBeer(): Beer?

    fun countPlacedBeersForYear(year: Int): Long
}