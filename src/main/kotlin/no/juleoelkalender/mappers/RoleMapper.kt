package no.juleoelkalender.mappers

import no.juleoelkalender.entity.RoleEntity
import no.juleoelkalender.model.Role
import org.springframework.stereotype.Component

@Component
class RoleMapper(private val authorityMapper: AuthorityMapper) : BaseMapper<Role, RoleEntity> {
    override fun entityToModel(entity: RoleEntity): Role = Role(
        entity.id, entity.name,
        entity.authorities.map { authorityMapper.entityToModel(it) }.toSet()
    )

    override fun modelToEntity(model: Role): RoleEntity = RoleEntity(
        model.id, model.name,
        model.authorities.map { authorityMapper.modelToEntity(it) }.toMutableSet(), mutableSetOf()
    )
}
