package com.wicketschool.repository;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

/**
 * A sort order requested by the UI (for example by a clickable data table header).
 * <p>
 * The property name comes from the browser, so it must never be concatenated into JPQL as is.
 * {@link #toOrderBy(Sort, String, Set, String)} only accepts whitelisted property names.
 */
public record Sort(String property, boolean ascending) implements Serializable {

    public static Sort asc(String property) {
        return new Sort(property, true);
    }

    public static Sort desc(String property) {
        return new Sort(property, false);
    }

    /**
     * Builds a safe {@code order by} clause.
     *
     * @param sort            the requested sort; may be {@code null}
     * @param alias           the JPQL alias of the entity, e.g. {@code "u"}
     * @param allowed         property names the caller allows sorting by
     * @param defaultProperty used when the sort is {@code null} or names a property not allowed
     */
    public static String toOrderBy(Sort sort, String alias, Set<String> allowed, String defaultProperty) {
        Objects.requireNonNull(alias, "alias");
        boolean valid = sort != null && allowed.contains(sort.property());
        String property = valid ? sort.property() : defaultProperty;
        String direction = valid && !sort.ascending() ? "desc" : "asc";
        return " order by " + alias + "." + property + " " + direction;
    }
}
