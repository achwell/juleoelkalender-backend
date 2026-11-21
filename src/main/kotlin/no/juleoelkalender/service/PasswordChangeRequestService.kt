package no.juleoelkalender.service

import no.juleoelkalender.model.PasswordChangeRequest
import no.juleoelkalender.model.UpdatePasswordChangeRequest
import java.time.ZonedDateTime
import java.util.UUID

interface PasswordChangeRequestService : BaseService<UUID, PasswordChangeRequest> {
    fun update(id: UUID, request: UpdatePasswordChangeRequest): PasswordChangeRequest?

    fun deleteExpiredBefore(cutoff: ZonedDateTime): Int
}
