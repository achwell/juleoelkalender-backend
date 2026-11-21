package no.juleoelkalender.repository

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DuplicateKeyException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:unique-role-and-token;NON_KEYWORDS=USER"])
@ActiveProfiles("test")
@Transactional
class UniqueRoleAndCalendarTokenIntegrationTest @Autowired constructor(private val jdbc: JdbcTemplate) {
    @Test
    fun `calendar tokens cannot share the same token value`() {
        val originalId = UUID.randomUUID()
        insertToken(originalId, "Original group")

        assertThrows<DuplicateKeyException> { insertToken(UUID.randomUUID(), "Different group") }

        assertEquals(originalId, jdbc.queryForObject("SELECT id FROM calendar_token WHERE token = 'test-token'", UUID::class.java))
    }

    @Test
    fun `roles cannot share the same name`() {
        val originalId = UUID.randomUUID()
        jdbc.update("INSERT INTO role (id, name) VALUES (?, 'ROLE_USER')", originalId)

        assertThrows<DuplicateKeyException> {
            jdbc.update("INSERT INTO role (id, name) VALUES (?, 'ROLE_USER')", UUID.randomUUID())
        }

        assertEquals(originalId, jdbc.queryForObject("SELECT id FROM role WHERE name = 'ROLE_USER'", UUID::class.java))
    }

    private fun insertToken(id: UUID, name: String) {
        jdbc.update(
            """INSERT INTO calendar_token (id, token, name, active, created_at, updated_at)
               VALUES (?, 'test-token', ?, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            id, name
        )
    }
}
