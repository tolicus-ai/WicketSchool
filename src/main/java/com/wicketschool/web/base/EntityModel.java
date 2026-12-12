package com.wicketschool.web.base;

import com.wicketschool.domain.BaseEntity;
import org.apache.wicket.model.LoadableDetachableModel;
import org.danekja.java.util.function.serializable.SerializableFunction;

/**
 * A detachable model for a JPA entity: only the entity's <em>id</em> is kept between requests.
 * <p>
 * During a request the entity is loaded once (on first access) and cached; at the end of the
 * request Wicket calls {@code detach()}, the cached entity is dropped, and only the id and the
 * loader are serialized with the page.
 *
 * <pre>{@code
 * IModel<User> user = new EntityModel<>(userId, userService::getById);
 * }</pre>
 *
 * The loader is usually a method reference to a {@code @SpringBean} service. That works because
 * Wicket injects serializable proxies, not the real Spring beans.
 */
public class EntityModel<T extends BaseEntity> extends LoadableDetachableModel<T> {

    private final Long id;
    private final SerializableFunction<Long, T> loader;

    /** Starts detached: the entity is loaded on first access. */
    public EntityModel(Long id, SerializableFunction<Long, T> loader) {
        this.id = id;
        this.loader = loader;
    }

    /** Starts attached with an already loaded entity (e.g. a row of a data provider). */
    public EntityModel(T entity, SerializableFunction<Long, T> loader) {
        super(entity);
        this.id = entity.getId();
        this.loader = loader;
    }

    public Long getId() {
        return id;
    }

    @Override
    protected T load() {
        return loader.apply(id);
    }
}
