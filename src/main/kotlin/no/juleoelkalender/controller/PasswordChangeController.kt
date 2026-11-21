package no.juleoelkalender.controller

import jakarta.validation.Valid
import no.juleoelkalender.exception.NotFoundException
import no.juleoelkalender.model.CreatePasswordChangeRequest
import no.juleoelkalender.model.PasswordChangeRequest
import no.juleoelkalender.model.UpdatePasswordChangeRequest
import no.juleoelkalender.model.User
import no.juleoelkalender.service.PasswordChangeRequestService
import no.juleoelkalender.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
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
@RequestMapping("/api/v1/passwordchange")
class PasswordChangeController(
    private val passwordChangeRequestService: PasswordChangeRequestService,
    private val userService: UserService
) {
    @get:PreAuthorize("isAnonymous()")
    @get:GetMapping
    val passwordChangeRequests: ResponseEntity<Set<PasswordChangeRequest>>
        get() = ResponseEntity.ok(passwordChangeRequestService.all)

    @GetMapping(path = ["/{id}"])
    @PreAuthorize("isAnonymous()")
    fun getPasswordChangeRequestById(@PathVariable id: UUID): ResponseEntity<PasswordChangeRequest> {
        val passwordChangeRequest = passwordChangeRequestService.getById(id)
            ?: throw NotFoundException("Password change request with id $id not found")
        return ResponseEntity.ok(passwordChangeRequest)
    }

    @PostMapping
    @PreAuthorize("isAnonymous()")
    @Throws(URISyntaxException::class)
    @ResponseStatus(HttpStatus.CREATED)
    fun createPasswordChangeRequest(
        @Valid @RequestBody request: CreatePasswordChangeRequest
    ): ResponseEntity<PasswordChangeRequest> {
        return ResponseEntity.created(URI("/changepassword")).body(passwordChangeRequestService.create(request.toPasswordChangeRequest()))
    }

    @PutMapping(path = ["/{id}"])
    @PreAuthorize("hasAuthority('user:update_other')")
    fun updatePasswordChangeRequest(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdatePasswordChangeRequest
    ): ResponseEntity<PasswordChangeRequest> {
        val updated = passwordChangeRequestService.update(id, request)
            ?: throw NotFoundException("Password change request with id $id not found")
        return ResponseEntity.ok(updated)
    }

    @PutMapping(path = ["/{email}/{password}"])
    @PreAuthorize("isAnonymous()")
    fun updatePassword(
        @PathVariable email: String,
        @PathVariable password: String
    ): ResponseEntity<User> {
        return ResponseEntity.ok(userService.updatePassword(email, password))
    }

    @DeleteMapping(path = ["/{id}"])
    @PreAuthorize("isAnonymous()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePasswordChangeRequest(@PathVariable id: UUID): ResponseEntity<Void> {
        passwordChangeRequestService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
