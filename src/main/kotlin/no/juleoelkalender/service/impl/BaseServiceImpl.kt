package no.juleoelkalender.service.impl

import no.juleoelkalender.mappers.BaseMapper
import no.juleoelkalender.service.BaseService
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional

abstract class BaseServiceImpl<PK : Any, T : Any, E : Any> protected constructor(protected val repository: JpaRepository<E, PK>, protected val mapper: BaseMapper<T, E>) : BaseService<PK, T> {

    @get:Transactional(readOnly = true)
    override val all: Set<T>
        get() = repository.findAll().mapTo(linkedSetOf()) { postGet(mapper.entityToModel(it)) }

    @Transactional(readOnly = true)
    override fun getById(id: PK): T? {
        val entity = repository.findById(id)
        return if (entity.isPresent) {
            postGet(mapper.entityToModel(entity.get()))
        } else null
    }

    @Transactional
    override fun create(model: T): T {
        return mapper.entityToModel(repository.save(preCreate(model)))
    }

    @Transactional
    override fun update(id: PK, model: T): T? =
        updateEntity(id) { mapModelToEntity(model, it) }

    protected fun updateEntity(id: PK, change: (E) -> Unit): T? =
        repository.findById(id).map {
            change(it)
            mapper.entityToModel(repository.save(it))
        }.orElse(null)

    @Transactional
    override fun delete(id: PK): Boolean {
        preDelete(id)
        if (repository.existsById(id)) {
            repository.deleteById(id)
            return true
        }
        return false
    }


    @Throws(RuntimeException::class)
    protected open fun preDelete(id: PK) {
    }

    protected open fun postGet(model: T): T {
        return model
    }

    protected open fun preCreate(model: T): E {
        return mapper.modelToEntity(model)
    }

    protected abstract fun mapModelToEntity(model: T, entity: E)
}
