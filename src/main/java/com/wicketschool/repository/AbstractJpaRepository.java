package com.wicketschool.repository;

import com.wicketschool.domain.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;

/**
 * The CRUD operations every repository needs, written once with the plain JPA
 * {@link EntityManager} (Hibernate is the provider underneath).
 * <p>
 * Repositories contain <em>queries only</em>; transactions are demarcated one level up, in the
 * service layer.
 */
public abstract class AbstractJpaRepository<T extends BaseEntity> {

    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> entityType;

    protected AbstractJpaRepository(Class<T> entityType) {
        this.entityType = entityType;
    }

    public Optional<T> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(entityManager.find(entityType, id));
    }

    public T save(T entity) {
        if (entity.isNew()) {
            entityManager.persist(entity);
            return entity;
        }
        return entityManager.merge(entity);
    }

    public void delete(T entity) {
        entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
    }

    public long count() {
        return entityManager
                .createQuery("select count(e) from " + entityType.getSimpleName() + " e", Long.class)
                .getSingleResult();
    }
}
