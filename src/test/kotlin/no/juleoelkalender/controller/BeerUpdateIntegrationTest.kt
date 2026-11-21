package no.juleoelkalender.controller

import no.juleoelkalender.RestResponseEntityExceptionHandler
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.getBeer
import no.juleoelkalender.repository.BeerStyleRepository
import no.juleoelkalender.service.BeerService
import no.juleoelkalender.service.LocalesService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.bind.MethodArgumentNotValidException
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import java.sql.SQLException
import java.util.UUID

@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:beer-update;NON_KEYWORDS=USER"])
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BeerUpdateIntegrationTest @Autowired constructor(
    private val beerService: BeerService,
    private val localesService: LocalesService,
    private val beerStyleRepository: BeerStyleRepository,
    private val jsonMapper: JsonMapper,
    private val jdbc: JdbcTemplate
) {
    @Test
    fun `POST rejects invalid input before registering a style`() {
        val beer = getBeer().copy(name = " ", style = "Style ${UUID.randomUUID()}", desiredDate = 25)

        val result = mvc.perform(
            post("/api/v1/beer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsBytes(beer))
        ).andExpect(status().isBadRequest).andReturn()

        val failure = assertInstanceOf(MethodArgumentNotValidException::class.java, result.resolvedException)
        assertEquals(setOf("name", "desiredDate"), failure.bindingResult.fieldErrors.map { it.field }.toSet())
        assertNull(beerStyleRepository.findBeerStyleEntitiesByNameIgnoreCase(beer.style))
    }

    private val brewerId = UUID.randomUUID()
    private val brewerEmail = "beer-create@example.no"
    private val mvc = MockMvcBuilders.standaloneSetup(BeerController(beerService, localesService))
        .setControllerAdvice(RestResponseEntityExceptionHandler())
        .build()

    @BeforeAll
    fun insertBrewer() {
        val roleId = UUID.randomUUID()
        jdbc.update("INSERT INTO role (id, name) VALUES (?, 'ROLE_USER')", roleId)
        jdbc.update(
            """INSERT INTO "USER" (id, first_name, last_name, email, password, role_id, locked,
                                   image_silhouette, created_at, updated_at)
               VALUES (?, 'Test', 'Brewer', ?, 'unused', ?, false, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)""",
            brewerId, brewerEmail, roleId
        )
    }

    @ParameterizedTest
    @ValueSource(booleans = [false, true])
    fun `creating a beer returns 201 and its generated ID`(sendId: Boolean) {
        val beer = getBeer().copy(id = UUID.randomUUID(), name = "Test beer", style = "Style ${UUID.randomUUID()}")
        val body = jsonMapper.valueToTree<ObjectNode>(beer)
        if (!sendId) {
            body.remove("id")
        }

        val result = asBrewer {
            mvc.perform(
                post("/api/v1/beer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsBytes(body))
            ).andExpect(status().isCreated).andReturn()
        }

        val returnedId = UUID.fromString(jsonMapper.readTree(result.response.contentAsByteArray).path("id").asString())
        assertNotEquals(beer.id, returnedId)
        assertEquals(
            returnedId,
            jdbc.queryForObject("SELECT id FROM beer WHERE style = ? AND user_id = ?", UUID::class.java, beer.style, brewerId)
        )
        assertEquals(beer.style, beerStyleRepository.findBeerStyleEntitiesByNameIgnoreCase(beer.style)?.name)
    }

    @Test
    fun `a failed beer save rolls back the new style`() {
        val beer = getBeer().copy(id = UUID.randomUUID(), name = "a".repeat(256), style = "Style ${UUID.randomUUID()}")

        val failure = assertThrows<DataIntegrityViolationException> {
            asBrewer { beerService.create(beer) }
        }

        assertEquals("22001", assertInstanceOf(SQLException::class.java, failure.mostSpecificCause).sqlState)
        assertEquals(emptyList<UUID>(), jdbc.queryForList("SELECT id FROM beer WHERE style = ?", UUID::class.java, beer.style))
        assertNull(beerStyleRepository.findBeerStyleEntitiesByNameIgnoreCase(beer.style))
    }

    @Test
    fun `PUT updates the beer identified by the URL when the body omits ID`() {
        val beer = asBrewer {
            beerService.create(getBeer().copy(name = "Original beer", style = "Original style"))
        }
        val style = "Style ${UUID.randomUUID()}"
        val body = jsonMapper.valueToTree<ObjectNode>(
            beer.copy(name = "Updated beer", style = style, abv = 5.5, desiredDate = 18)
        )
        body.remove("id")

        val response = mvc.perform(
            put("/api/v1/beer/{id}", beer.id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsBytes(body))
        ).andExpect(status().isOk).andReturn().response

        assertEquals(beer.id.toString(), jsonMapper.readTree(response.contentAsByteArray).path("id").asString())
        val stored = requireNotNull(beerService.getById(beer.id))
        assertEquals("Updated beer", stored.name)
        assertEquals(style, stored.style)
        assertEquals(5.5, stored.abv)
        assertEquals(18, stored.desiredDate)
        assertEquals(beer.brewer.id, stored.brewer.id)
    }

    @Test
    fun `updating an unknown beer returns 404 without registering its style`() {
        val beer = getBeer().copy(id = UUID.randomUUID(), name = "Test beer", style = "Style ${UUID.randomUUID()}")
        val body = jsonMapper.valueToTree<ObjectNode>(beer)
        body.remove("id")
        val result = mvc.perform(
            put("/api/v1/beer/{id}", beer.id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsBytes(body))
        ).andExpect(status().isNotFound).andReturn()

        assertInstanceOf(NotFoundException::class.java, result.resolvedException)
        assertNull(beerStyleRepository.findBeerStyleEntitiesByNameIgnoreCase(beer.style))
    }

    private fun <T> asBrewer(action: () -> T): T {
        val originalContext = SecurityContextHolder.getContext()
        SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext().apply {
            authentication = UsernamePasswordAuthenticationToken(brewerEmail, null, emptyList())
        })
        return try {
            action()
        } finally {
            SecurityContextHolder.setContext(originalContext)
        }
    }
}
