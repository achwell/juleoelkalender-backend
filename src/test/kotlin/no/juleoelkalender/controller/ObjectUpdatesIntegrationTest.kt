package no.juleoelkalender.controller

import no.juleoelkalender.model.UpdateUserRequest
import no.juleoelkalender.service.UserService
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.AuthorityUtils
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import java.util.UUID

@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:object-updates;NON_KEYWORDS=USER"])
@ActiveProfiles("test")
class ObjectUpdatesIntegrationTest @Autowired constructor(
    context: WebApplicationContext,
    private val jdbc: JdbcTemplate,
    private val users: UserService
) {
    private val mvc = MockMvcBuilders.webAppContextSetup(context).build()
    private val userId = UUID.randomUUID()
    private val calendarId = UUID.randomUUID()
    private val tokenId = UUID.randomUUID()
    private val beerId = UUID.randomUUID()
    private val placementId = UUID.randomUUID()
    private val reviewId = UUID.randomUUID()
    private val styleId = UUID.randomUUID()
    private val passwordRequestId = UUID.randomUUID()

    @BeforeEach
    fun authorizeUpdates() {
        authenticate(
            "brewer@example.no", "calendar:update", "calendartoken:update", "beerstyle:update",
            "beercalendar:update", "review:update", "user:update", "user:update_other"
        )
    }

    @AfterEach
    fun clearAuthentication() {
        SecurityContextHolder.clearContext()
        jdbc.update("DELETE FROM review WHERE reviewer_id = ?", userId)
        jdbc.update("DELETE FROM beer_calendar WHERE id = ?", placementId)
        jdbc.update("DELETE FROM beer WHERE id = ?", beerId)
        jdbc.update("DELETE FROM beer_style WHERE id = ?", styleId)
        jdbc.update("DELETE FROM calendar WHERE id = ?", calendarId)
        jdbc.update("DELETE FROM user_calendar_token WHERE user_id = ?", userId)
        jdbc.update("DELETE FROM calendar_token WHERE id = ?", tokenId)
        jdbc.update("DELETE FROM password_change_request WHERE id = ?", passwordRequestId)
        jdbc.update("""DELETE FROM "USER" WHERE id = ?""", userId)
    }

    @Test
    fun `PUT updates each object by URL ID without an ID in the request body`() {
        insertFixtures()

        update("calendar", calendarId, """{"name":"Updated calendar","year":2026,"published":true,"archived":false}""")
        update("admin/calendartoken", tokenId, """{"name":"Updated token","token":"calendar-token","active":true}""")
        update("beerstyle", styleId, """{"name":"Porter"}""")
        update("beercalendar", placementId, """{"calendarId":"$calendarId","beerId":"$beerId","day":18}""")
        update(
            "review", reviewId,
            """{"ratingLabel":2,"ratingLooks":2,"ratingSmell":6,"ratingTaste":12,
                "ratingFeel":3,"ratingOverall":7,"comment":"Updated review"}"""
        )
        update(
            "user", userId,
            """{"firstName":"Updated","lastName":"Brewer","email":"brewer@example.no",
                "role":{"name":"ROLE_USER","id":""},"calendarToken":[{"token":"calendar-token","id":""}],"locked":false}"""
        )
        update("passwordchange", passwordRequestId, """{"token":"updated-token","email":"brewer@example.no"}""")

        assertEquals("Updated calendar", text("calendar", "name", calendarId))
        assertEquals("Updated token", text("calendar_token", "name", tokenId))
        assertEquals("Porter", text("beer_style", "name", styleId))
        assertEquals(18, jdbc.queryForObject("SELECT calendar_day FROM beer_calendar WHERE id = ?", Int::class.javaObjectType, placementId))
        assertEquals("Updated review", text("review", "comment", reviewId))
        assertEquals("Updated", text("\"USER\"", "first_name", userId))
        assertEquals("updated-token", text("password_change_request", "token", passwordRequestId))
    }

    @Test
    fun `a profile update requires ownership or permission to manage users`() {
        insertUser()
        authenticate("different@example.no", "user:update")
        val request = UpdateUserRequest("Changed", null, "Brewer", "brewer@example.no", null)

        assertThrows<AccessDeniedException> { users.update(userId, request) }
        assertEquals("Original", text("\"USER\"", "first_name", userId))

        authenticate("brewer@example.no", "user:update")
        val updated = requireNotNull(users.update(userId, request.copy(locked = true)))
        assertEquals("Changed", updated.firstName)
        assertEquals(false, updated.locked)
    }

    private fun update(path: String, id: UUID, body: String) {
        mvc.perform(put("/api/v1/$path/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id.toString()))
    }

    private fun authenticate(email: String, vararg authorities: String) {
        SecurityContextHolder.getContext().authentication =
            UsernamePasswordAuthenticationToken(email, null, AuthorityUtils.createAuthorityList(*authorities))
    }

    private fun text(table: String, column: String, id: UUID): String? =
        jdbc.queryForObject("SELECT $column FROM $table WHERE id = ?", String::class.java, id)

    private fun insertUser() {
        val roleId = jdbc.queryForList("SELECT id FROM role WHERE name = 'ROLE_USER'", UUID::class.java).firstOrNull()
            ?: UUID.randomUUID().also { jdbc.update("INSERT INTO role (id, name) VALUES (?, 'ROLE_USER')", it) }
        jdbc.update(
            """INSERT INTO "USER" (id, first_name, last_name, email, password, role_id, locked,
                                   image_silhouette, created_at, updated_at)
               VALUES (?, 'Original', 'Brewer', 'brewer@example.no', 'unused', ?, false, false,
                       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            userId, roleId
        )
    }

    private fun insertFixtures() {
        insertUser()
        jdbc.update(
            """INSERT INTO calendar_token (id, name, token, active, created_at, updated_at)
               VALUES (?, 'Calendar token', 'calendar-token', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            tokenId
        )
        jdbc.update(
            """INSERT INTO calendar (id, name, calendar_year, published, archived, calendar_token_id, created_at, updated_at)
               VALUES (?, 'Calendar', 2026, false, false, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            calendarId, tokenId
        )
        jdbc.update("INSERT INTO beer_style (id, name) VALUES (?, 'Stout')", styleId)
        jdbc.update(
            """INSERT INTO beer (id, name, style, abv, ibu, ebc, brewed_date, bottle_date, archived, user_id, created_at, updated_at)
               VALUES (?, 'Beer', 'Stout', 5.0, 20.0, 50.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
                       false, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            beerId, userId
        )
        jdbc.update("INSERT INTO beer_calendar (id, calendar_id, beer_id, calendar_day) VALUES (?, ?, ?, 12)", placementId, calendarId, beerId)
        jdbc.update(
            """INSERT INTO review (id, rating_label, rating_looks, rating_smell, rating_taste, rating_feel, rating_overall,
                                   comment, beer_id, calendar_id, reviewer_id, created_at, updated_at)
               VALUES (?, 1, 1, 1, 1, 1, 1, 'Original review', ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            reviewId, beerId, calendarId, userId
        )
        jdbc.update(
            """INSERT INTO password_change_request (id, token, email, created, updated)
               VALUES (?, 'original-token', 'brewer@example.no', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            passwordRequestId
        )
    }
}
