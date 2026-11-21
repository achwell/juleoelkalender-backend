package no.juleoelkalender.repository

import jakarta.persistence.LockModeType
import no.juleoelkalender.entity.CalendarTokenEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface CalendarTokenRepository : JpaRepository<CalendarTokenEntity, UUID> {
    fun findCalendarTokenByToken(token: String): CalendarTokenEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select token from CalendarTokenEntity token where token.active = true order by token.id")
    fun lockActiveTokens(): List<CalendarTokenEntity>

    fun countByActiveTrueAndIdNot(id: UUID): Long
}
