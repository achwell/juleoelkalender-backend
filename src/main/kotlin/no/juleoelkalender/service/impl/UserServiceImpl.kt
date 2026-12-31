package no.juleoelkalender.service.impl

import no.juleoelkalender.entity.UserEntity
import no.juleoelkalender.exception.UserExistException
import no.juleoelkalender.mappers.UserMapper
import no.juleoelkalender.model.RoleName
import no.juleoelkalender.model.UpdateUserRequest
import no.juleoelkalender.model.User
import no.juleoelkalender.repository.CalendarTokenRepository
import no.juleoelkalender.repository.DeviceRepository
import no.juleoelkalender.repository.RoleRepository
import no.juleoelkalender.repository.UserRepository
import no.juleoelkalender.service.LocalesService
import no.juleoelkalender.service.UserService
import no.juleoelkalender.utils.ExcelGenerator
import org.apache.commons.lang3.ObjectUtils
import org.jspecify.annotations.NullMarked
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.ZonedDateTime
import java.util.UUID

@Service
class UserServiceImpl(
    private val userRepository: UserRepository, private val calendarTokenRepository: CalendarTokenRepository,
    private val roleRepository: RoleRepository, mapper: UserMapper, private val passwordEncoder: PasswordEncoder,
    private val excelGenerator: ExcelGenerator, private val localesService: LocalesService,
    private val deviceRepository: DeviceRepository
) : BaseServiceImpl<UUID, User, UserEntity>(userRepository, mapper), UserService {

    @Transactional(readOnly = true)
    @NullMarked
    @Throws(UsernameNotFoundException::class)
    override fun loadUserByUsername(email: String): UserDetails {
        val userEntity = userRepository.findByEmailIgnoreCase(email)
            ?: throw UsernameNotFoundException("User with email: $email not found !")
        val user = mapper.entityToModel(userEntity)
        user.calendarToken = user.calendarToken.filter { it.active }.toSet()
        return postGet(user)
    }

    @Transactional
    override fun updatePassword(email: String, password: String): User {
        val userEntity = userRepository.findByEmailIgnoreCase(email)
            ?: throw UsernameNotFoundException("User with email: $email not found !")
        userEntity.password = passwordEncoder.encode(password)!!
        return mapper.entityToModel(repository.save(userEntity))
    }

    @Transactional(readOnly = true)
    override fun getUsersXlsx(locale: String): ByteArray {
        val headers = arrayOf(
            localesService.getString(locale, "pages.users.name"),
            localesService.getString(locale, "pages.users.email"),
            localesService.getString(locale, "pages.users.area"),
            localesService.getString(locale, "pages.users.role"),
            localesService.getString(locale, "pages.users.numberofbeers")
        )
        val rowData = all.map {
            val role = localesService.getString(
                locale,
                it.role.name.name.lowercase().replace("_", ".")
            )
            arrayOf<Any>(
                it.name, it.email, it.area ?: "", role,
                it.beers.size
            )
        }.toList()
        val sheetname = localesService.getString(locale, "menu.users")
        return excelGenerator.generateReport(sheetname, headers, rowData)
    }

    override fun countUsers(): Long = userRepository.count()

    override fun countActiveUsers(): Long = userRepository.countDistinctByCalendarToken_ActiveTrue()

    @Transactional(readOnly = true)
    override fun getNewestUser(): User? = userRepository.findFirstByOrderByCreatedDateDesc()
        ?.let { postGet(mapper.entityToModel(it)) }

    @Transactional(readOnly = true)
    override fun getNewestActiveUser(): User? = userRepository.findFirstByCalendarToken_ActiveTrueOrderByCreatedDateDesc()
        ?.let { postGet(mapper.entityToModel(it)) }

    override fun preCreate(model: User): UserEntity {
        val existingUser = userRepository.findByEmailIgnoreCase(model.email)
        if (existingUser != null) {
            throw UserExistException("Brukeren finnes allerede")
        }
        val role = roleRepository.findRoleEntityByName(model.role.name)
        val calendarTokens = model.calendarToken.mapNotNull { calendarTokenRepository.findCalendarTokenByToken(it.token) }.toMutableSet()
        model.pwd = passwordEncoder.encode(model.pwd)!!
        val userEntity = mapper.modelToEntity(model)
        userEntity.id = null
        userEntity.role = role!!
        userEntity.calendarToken = calendarTokens
        userEntity.updatedDate = ZonedDateTime.now()
        return userEntity
    }

    override fun postGet(model: User): User {
        val securityContext = SecurityContextHolder.getContext()
        if (securityContext.authentication == null || securityContext.authentication!!.authorities.none { "user:seelogintime" == it.authority }
        ) {
            model.lastLoginDate = null
        }
        return model
    }

    @Transactional
    override fun update(id: UUID, request: UpdateUserRequest): User? = updateEntity(id) { entity ->
        val authentication = SecurityContextHolder.getContext().authentication
        val canManageUsers = authentication?.authorities.orEmpty().any { it.authority == "user:update_other" }
        if (!canManageUsers && authentication?.name?.equals(entity.email, ignoreCase = true) != true) {
            throw AccessDeniedException("Ikke lov å oppdatere andre brukere")
        }

        if (canManageUsers) {
            request.role?.let { entity.role = requireRole(it.name) }
            request.locked?.let { entity.locked = it }
            request.calendarToken?.let { tokens -> entity.calendarToken = resolveCalendarTokens(tokens.map { it.token }) }
        }
        applyProfile(entity, request.firstName, request.middleName, request.lastName, request.email, request.area)
        request.password?.takeIf { it.isNotBlank() }?.let { updatePasswordIfChanged(entity, it) }
    }

    override fun mapModelToEntity(model: User, entity: UserEntity) {
        entity.role = requireRole(model.role.name)
        entity.locked = model.locked
        applyProfile(entity, model.firstName, model.middleName, model.lastName, model.email, model.area)
        entity.facebookUserId = model.facebookUserId
        entity.imageUrl = model.imageUrl
        entity.imageHeight = model.imageHeight
        entity.imageWidth = model.imageWidth
        entity.imageSilhouette = model.imageSilhouette
        entity.calendarToken = resolveCalendarTokens(model.calendarToken.map { it.token })
        updatePasswordIfChanged(entity, model.pwd)
    }

    private fun applyProfile(entity: UserEntity, firstName: String, middleName: String?, lastName: String, email: String, area: String?) {
        entity.firstName = firstName
        entity.middleName = middleName
        entity.lastName = lastName
        entity.email = email
        entity.area = area
    }

    private fun requireRole(name: RoleName) = requireNotNull(roleRepository.findRoleEntityByName(name))

    private fun resolveCalendarTokens(tokens: List<String>) =
        tokens.mapNotNull(calendarTokenRepository::findCalendarTokenByToken).toMutableSet()

    private fun updatePasswordIfChanged(entity: UserEntity, password: String) {
        if (ObjectUtils.notEqual(entity.password, password)) {
            entity.password = passwordEncoder.encode(password)!!
        }
    }

    @Throws(RuntimeException::class)
    override fun preDelete(id: UUID) {
        deviceRepository.deleteByUserId(id)
        super.preDelete(id)
    }
}