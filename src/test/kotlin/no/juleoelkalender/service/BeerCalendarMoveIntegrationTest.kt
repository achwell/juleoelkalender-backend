package no.juleoelkalender.service

import jakarta.persistence.EntityManager
import no.juleoelkalender.RestResponseEntityExceptionHandler
import no.juleoelkalender.controller.BeerCalendarController
import no.juleoelkalender.controller.BeerController
import no.juleoelkalender.entity.BeerCalendarEntity
import no.juleoelkalender.entity.BeerEntity
import no.juleoelkalender.entity.CalendarEntity
import no.juleoelkalender.entity.CalendarTokenEntity
import no.juleoelkalender.entity.RoleEntity
import no.juleoelkalender.entity.UserEntity
import no.juleoelkalender.model.Direction
import no.juleoelkalender.model.RoleName
import org.h2.api.Trigger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.support.TransactionTemplate
import tools.jackson.databind.json.JsonMapper
import java.sql.Connection
import java.sql.SQLException
import java.time.ZonedDateTime
import java.util.UUID
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS

@SpringBootTest(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:beer-calendar-move;NON_KEYWORDS=USER"
    ]
)
@ActiveProfiles("test")
class BeerCalendarMoveIntegrationTest @Autowired constructor(
    private val service: BeerCalendarService,
    private val entityManager: EntityManager,
    private val transactions: TransactionTemplate,
    private val jdbc: JdbcTemplate,
    private val jsonMapper: JsonMapper,
    private val beerService: BeerService,
    private val localesService: LocalesService
) {
    private val mvc = MockMvcBuilders.standaloneSetup(BeerCalendarController(service))
        .setControllerAdvice(RestResponseEntityExceptionHandler())
        .build()

    @Test
    fun `failure on the second update rolls back the entire swap`() {
        val (calendarId, firstId, secondId) = requireNotNull(transactions.execute {
            val (calendar, firstBeer, secondBeer) = insertCalendar("move")
            val first = persist(BeerCalendarEntity(null, 12, firstBeer, calendar))
            val second = persist(BeerCalendarEntity(null, 13, secondBeer, calendar))
            Triple(requireNotNull(calendar.id), requireNotNull(first.id), requireNotNull(second.id))
        })
        jdbc.execute(
            """CREATE TRIGGER fail_second_placement_update BEFORE UPDATE ON beer_calendar
                FOR EACH ROW CALL "${FailSecondUpdate::class.java.name}" """
        )
        try {
            val failure = assertThrows(DataIntegrityViolationException::class.java) {
                service.moveBeerCalendar(calendarId, 12, Direction.DOWN)
            }
            assertEquals("23514", (failure.mostSpecificCause as SQLException).sqlState)
            assertEquals(12, dayOf(firstId))
            assertEquals(13, dayOf(secondId))
        } finally {
            jdbc.execute("DROP TRIGGER fail_second_placement_update")
        }
    }

    @Test
    fun `POST places the beer in the requested slot and returns its generated ID`() {
        val (calendarId, beerId) = requireNotNull(transactions.execute {
            val (calendar, beer) = insertCalendar("create")
            requireNotNull(calendar.id) to requireNotNull(beer.id)
        })
        val response = placeBeer(calendarId, beerId, 18).andExpect(status().isCreated).andExpect(header().exists("Location")).andReturn().response

        val placementId = UUID.fromString(jsonMapper.readTree(response.contentAsByteArray).path("id").asString())
        assertEquals("/api/v1/beercalendar/$placementId", response.getHeader("Location"))
        assertEquals(
            placementId,
            jdbc.queryForObject(
                "SELECT id FROM beer_calendar WHERE calendar_id = ? AND beer_id = ? AND calendar_day = ?",
                UUID::class.java, calendarId, beerId, 18
            )
        )
    }

    @Test
    fun `only one of two concurrent requests can fill the same slot`() {
        val (calendarId, firstBeerId, secondBeerId) = requireNotNull(transactions.execute {
            val (calendar, firstBeer, secondBeer) = insertCalendar("concurrent")
            Triple(requireNotNull(calendar.id), requireNotNull(firstBeer.id), requireNotNull(secondBeer.id))
        })
        val start = CyclicBarrier(2)
        val results = Executors.newFixedThreadPool(2).use { executor ->
            listOf(firstBeerId, secondBeerId).map { beerId ->
                executor.submit<Int> {
                    start.await(10, SECONDS)
                    placeBeer(calendarId, beerId, 18).andReturn().response.status
                }
            }.map { it.get(10, SECONDS) }
        }

        assertEquals(listOf(201, 409), results.sorted())
        val winningBeerId = if (results.first() == 201) firstBeerId else secondBeerId
        assertEquals(
            listOf(winningBeerId),
            jdbc.queryForList(
                "SELECT beer_id FROM beer_calendar WHERE calendar_id = ? AND calendar_day = ?",
                UUID::class.java, calendarId, 18
            )
        )
    }

    @Test
    fun `deleting a placed beer returns conflict and keeps both rows`() {
        val (beerId, placementId) = requireNotNull(transactions.execute {
            val (calendar, beer) = insertCalendar("delete")
            val placement = persist(BeerCalendarEntity(null, 18, beer, calendar))
            requireNotNull(beer.id) to requireNotNull(placement.id)
        })
        val beerMvc = MockMvcBuilders.standaloneSetup(BeerController(beerService, localesService))
            .setControllerAdvice(RestResponseEntityExceptionHandler())
            .build()
        val previousContext = SecurityContextHolder.getContext()
        SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext().apply {
            authentication = UsernamePasswordAuthenticationToken(
                "delete@example.no", null, listOf(SimpleGrantedAuthority("beer:delete"))
            )
        })
        try {
            beerMvc.perform(delete("/api/v1/beer/{id}", beerId)).andExpect(status().isConflict)
        } finally {
            SecurityContextHolder.setContext(previousContext)
        }

        assertEquals(beerId, jdbc.queryForObject("SELECT id FROM beer WHERE id = ?", UUID::class.java, beerId))
        assertEquals(beerId, jdbc.queryForObject("SELECT beer_id FROM beer_calendar WHERE id = ?", UUID::class.java, placementId))
    }

    @Test
    fun `swapping two occupied slots works with the unique constraint`() {
        val (calendarId, firstId, secondId) = requireNotNull(transactions.execute {
            val (calendar, firstBeer, secondBeer) = insertCalendar("swap")
            val first = persist(BeerCalendarEntity(null, 12, firstBeer, calendar))
            val second = persist(BeerCalendarEntity(null, 13, secondBeer, calendar))
            Triple(requireNotNull(calendar.id), requireNotNull(first.id), requireNotNull(second.id))
        })

        mvc.perform(post("/api/v1/beercalendar/move/{calendarId}/{day}/{direction}", calendarId, 12, Direction.DOWN))
            .andExpect(status().isNoContent)

        assertEquals(13, dayOf(firstId))
        assertEquals(12, dayOf(secondId))
    }

    private fun placeBeer(calendarId: UUID, beerId: UUID, day: Int) = mvc.perform(
        post("/api/v1/beercalendar")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"calendarId":"$calendarId","beerId":"$beerId","day":$day}""")
    )

    private fun dayOf(id: UUID): Int? =
        jdbc.queryForObject("SELECT calendar_day FROM beer_calendar WHERE id = ?", Int::class.javaObjectType, id)

    private fun insertCalendar(name: String): Triple<CalendarEntity, BeerEntity, BeerEntity> {
        val now = ZonedDateTime.now()
        val role = entityManager.createQuery("select r from RoleEntity r where r.name = :name", RoleEntity::class.java)
            .setParameter("name", RoleName.ROLE_USER)
            .resultList.firstOrNull()
            ?: persist(RoleEntity(UUID.randomUUID(), RoleName.ROLE_USER, mutableSetOf(), mutableSetOf()))
        val brewer = persist(
            UserEntity(
                UUID.randomUUID(), "Test", null, "Brewer", "$name@example.no", "unused", null, role, false,
                mutableSetOf(), mutableSetOf(), mutableSetOf(), mutableSetOf(), null, now, now,
                null, null, null, null, false
            )
        )
        val token = persist(
            CalendarTokenEntity(
                null, name, name, true, mutableSetOf(), mutableSetOf(), now, now
            )
        )
        val calendar = persist(
            CalendarEntity(
                null, name, 2026, false, false, mutableSetOf(), token, mutableSetOf(), now, now
            )
        )

        fun beer(name: String) = persist(
            BeerEntity(
                id = null, name = name, style = "Stout", description = null, abv = 5.0, ibu = 20.0,
                ebc = 50.0, recipe = null, untapped = null, brewedDate = now, bottleDate = now, archived = false,
                user = brewer, beerCalendars = mutableSetOf(), reviews = mutableSetOf(), createdDate = now,
                updatedDate = now, desiredDate = null
            )
        )
        return Triple(calendar, beer("First"), beer("Second"))
    }

    private fun <T : Any> persist(entity: T): T {
        // Generated IDs must start as null even when the entity exposes a non-null UUID.
        entity.javaClass.getDeclaredField("id").apply { isAccessible = true }.set(entity, null)
        entityManager.persist(entity)
        return entity
    }

    class FailSecondUpdate : Trigger {
        private var updates = 0

        override fun fire(connection: Connection, oldRow: Array<Any?>, newRow: Array<Any?>) {
            if (++updates == 2) {
                throw SQLException("Forced failure on the second placement update", "23514")
            }
        }
    }
}
