package no.juleoelkalender.controller

import no.juleoelkalender.RestResponseEntityExceptionHandler
import no.juleoelkalender.service.CalendarTokenService
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.MILLISECONDS
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.TimeoutException

@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:calendar-token-update;NON_KEYWORDS=USER"])
@ActiveProfiles("test")
class CalendarTokenControllerIntegrationTest @Autowired constructor(
    private val calendarTokenService: CalendarTokenService,
    private val jdbc: JdbcTemplate,
    private val transactions: TransactionTemplate
) {
    private val mvc = MockMvcBuilders.standaloneSetup(CalendarTokenController(calendarTokenService))
        .setControllerAdvice(RestResponseEntityExceptionHandler())
        .build()

    @AfterEach
    fun clearTokens() {
        jdbc.update("DELETE FROM calendar_token")
    }

    @Test
    fun `mismatched update IDs leave the last active token active`() {
        val activeId = insertToken("active", true)
        val inactiveId = insertToken("inactive", false)
        val result = deactivate(activeId, inactiveId).andExpect(status().isBadRequest).andReturn()

        assertNull(result.resolvedException)
        assertEquals(listOf(activeId), activeTokens())
    }

    @Test
    fun `concurrent deactivations leave one active token`() {
        val firstId = insertToken("first", true)
        val secondId = insertToken("second", true)
        val firstUpdated = CountDownLatch(1)
        val allowCommit = CountDownLatch(1)
        val secondStarted = CountDownLatch(1)

        Executors.newFixedThreadPool(2).use { executor ->
            val first = executor.submit {
                transactions.executeWithoutResult {
                    deactivate(firstId).andExpect(status().isOk)
                    firstUpdated.countDown()
                    assertTrue(allowCommit.await(10, SECONDS))
                }
            }
            try {
                assertTrue(firstUpdated.await(10, SECONDS))
                val second = executor.submit {
                    secondStarted.countDown()
                    deactivate(secondId).andExpect(status().isConflict)
                }
                assertTrue(secondStarted.await(10, SECONDS))
                assertThrows<TimeoutException> { second.get(250, MILLISECONDS) }
                allowCommit.countDown()
                first.get(10, SECONDS)
                second.get(10, SECONDS)
            } finally {
                allowCommit.countDown()
            }
        }

        assertEquals(listOf(secondId), activeTokens())
    }

    private fun deactivate(pathId: UUID, bodyId: UUID? = null) = mvc.perform(
        put("/api/v1/admin/calendartoken/{id}", pathId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                if (bodyId == null) """{"token":"updated","name":"Updated","active":false}"""
                else """{"id":"$bodyId","token":"updated","name":"Updated","active":false}"""
            )
    )

    private fun activeTokens() =
        jdbc.queryForList("SELECT id FROM calendar_token WHERE active = true", UUID::class.java)

    private fun insertToken(name: String, active: Boolean): UUID {
        val id = UUID.randomUUID()
        jdbc.update(
            """INSERT INTO calendar_token (id, token, name, active, created_at, updated_at)
               VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            id, name, name, active
        )
        return id
    }
}
