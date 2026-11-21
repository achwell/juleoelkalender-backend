package no.juleoelkalender.controller

import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.model.UpdateUserRequest
import no.juleoelkalender.model.User
import no.juleoelkalender.service.LocalesService
import no.juleoelkalender.service.UserService
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.net.URISyntaxException
import java.util.UUID

@RestController
@RequestMapping("/api/v1/user")
class UserController(private val userService: UserService, private val localesService: LocalesService) {
    @get:Operation(summary = "Hent alle brukere")
    @get:PreAuthorize("hasAuthority('user:read')")
    @get:GetMapping
    val users: ResponseEntity<Set<User>>
        get() = ResponseEntity.ok(userService.all)

    @GetMapping(path = ["/export/{locale}"])
    @PreAuthorize("hasAuthority('user:read')")
    @Operation(summary = "Eksporter alle brukere til Excel")
    fun getAllUsersExport(@PathVariable locale: String): ResponseEntity<ByteArray> {
        val fileName = localesService.getString(locale, "pages.users.excelexportfilename")
        return ResponseEntity.ok()
            .contentType(
                MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
            )
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fileName\"")
            .body(userService.getUsersXlsx(locale))
    }

    @GetMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('user:read')")
    @Operation(summary = "Hent en bruker basert på id")
    fun getUserById(@PathVariable id: UUID): ResponseEntity<User> {
        val user = userService.getById(id) ?: throw NotFoundException("User with id $id not found")
        return ResponseEntity.ok(user)
    }

    @GetMapping(path = ["/email/{email}"])
    @PreAuthorize("hasAuthority('user:read')")
    @Operation(summary = "Hent alle brukere basert på e-post")
    fun getUserByEmail(@PathVariable email: String): ResponseEntity<UserDetails> {
        return ResponseEntity.ok(userService.loadUserByUsername(email))
    }

    @PostMapping
    @PreAuthorize("hasAuthority('user:create')")
    @Operation(summary = "Opprett bruker")
    @Throws(URISyntaxException::class)
    @ResponseStatus(HttpStatus.CREATED)
    fun createUser(@Valid @RequestBody user: User): ResponseEntity<User> {
        return ResponseEntity.created(URI("/login")).body(userService.create(user))
    }

    @PutMapping(path = ["/{id}"])
    @PreAuthorize("hasAnyAuthority('user:update', 'user:update_other')")
    @Operation(summary = "Oppdater bruker")
    fun updateUser(@PathVariable id: UUID, @Valid @RequestBody request: UpdateUserRequest): ResponseEntity<User> {
        val updated = userService.update(id, request)
            ?: throw NotFoundException("User with id $id not found")
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('user:delete')")
    @Operation(summary = "Slett bruker")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteUser(@PathVariable id: UUID): ResponseEntity<Void> {
        userService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
