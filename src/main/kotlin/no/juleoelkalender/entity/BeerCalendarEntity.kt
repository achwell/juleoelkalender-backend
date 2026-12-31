package no.juleoelkalender.entity

import jakarta.persistence.Basic
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.UUID

internal const val BEER_CALENDAR_SLOT_CONSTRAINT = "uq_beer_calendar_slot"
internal const val BEER_CALENDAR_BEER_FOREIGN_KEY = "fk_beer_calendar_beer"

@Entity
@Table(
    name = "BeerCalendar",
    uniqueConstraints = [UniqueConstraint(name = BEER_CALENDAR_SLOT_CONSTRAINT, columnNames = ["calendar_id", "calendar_day"])]
)
class BeerCalendarEntity(
    @Id @GeneratedValue(strategy = GenerationType.UUID) @Column(name = "id", updatable = false, nullable = false) var id: UUID?,
    @Basic @Column(name = "calendar_day", nullable = false) var day: Int,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beer_id", nullable = false, foreignKey = ForeignKey(name = BEER_CALENDAR_BEER_FOREIGN_KEY))
    var beer: BeerEntity,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "calendar_id", referencedColumnName = "id", nullable = false) var calendar: CalendarEntity
)
