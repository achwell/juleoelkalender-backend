package no.juleoelkalender.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import java.util.UUID

@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:user-delete;NON_KEYWORDS=USER"])
@ActiveProfiles("test")
class UserDeleteIntegrationTest @Autowired constructor(
    private val userService: UserService,
    private val jdbc: JdbcTemplate
) {
    @Test
    fun `a user deletion blocked by a beer rolls back the device deletion`() {
        val roleId = UUID.randomUUID()
        val userId = UUID.randomUUID()
        val deviceId = UUID.randomUUID()
        jdbc.update("INSERT INTO role (id, name) VALUES (?, 'ROLE_USER')", roleId)
        jdbc.update(
            """INSERT INTO "USER" (id, first_name, last_name, email, password, role_id, locked,
                                   image_silhouette, created_at, updated_at)
               VALUES (?, 'Test', 'Brewer', 'delete@example.no', 'unused', ?, false, false,
                       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            userId, roleId
        )
        jdbc.update(
            """INSERT INTO device (id, mobile, user_id, created_at, updated_at)
               VALUES (?, false, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            deviceId, userId
        )
        jdbc.update(
            """INSERT INTO beer (id, name, style, abv, ibu, ebc, brewed_date, bottle_date,
                                 archived, user_id, created_at, updated_at)
               VALUES (?, 'Test beer', 'Stout', 5.0, 20.0, 50.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
                       false, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            UUID.randomUUID(), userId
        )

        assertThrows<DataIntegrityViolationException> { userService.delete(userId) }

        assertEquals(userId, jdbc.queryForObject("SELECT user_id FROM device WHERE id = ?", UUID::class.java, deviceId))
    }
}
