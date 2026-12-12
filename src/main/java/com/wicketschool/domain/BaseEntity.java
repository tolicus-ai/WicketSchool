package com.wicketschool.domain;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.Hibernate;

import java.util.Objects;

/**
 * Common base class of all entities: a generated numeric primary key and id-based equality.
 * <p>
 * Note that entities are deliberately <strong>not</strong> {@link java.io.Serializable}. Wicket
 * serializes pages between requests, and an entity stored directly in a page would be serialized
 * with it (stale data, lazy-loading errors, huge sessions). Pages keep entity <em>ids</em> and use
 * {@link org.apache.wicket.model.LoadableDetachableModel}s instead - the test suite verifies this
 * by serializing every page.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        return id != null && Objects.equals(id, ((BaseEntity) other).id);
    }

    @Override
    public int hashCode() {
        // constant per class, so the hash does not change when the id is assigned on persist
        return Hibernate.getClass(this).hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "#" + id;
    }
}
