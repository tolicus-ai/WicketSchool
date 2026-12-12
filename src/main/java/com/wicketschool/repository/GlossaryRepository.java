package com.wicketschool.repository;

import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Repository
public class GlossaryRepository extends AbstractJpaRepository<GlossaryEntry> {

    private static final Set<String> SORTABLE = Set.of("name", "category", "className");

    public GlossaryRepository() {
        super(GlossaryEntry.class);
    }

    /**
     * One page of entries matching an optional text filter and an optional category.
     * Both filters are optional: {@code null} or blank means "no filter".
     */
    public List<GlossaryEntry> findPage(String text, GlossaryCategory category, long first, long count, Sort sort) {
        String jpql = "select g from GlossaryEntry g" + where(text, category) + Sort.toOrderBy(sort, "g", SORTABLE, "name");
        TypedQuery<GlossaryEntry> query = entityManager.createQuery(jpql, GlossaryEntry.class);
        bind(query, text, category);
        return query.setFirstResult(Math.toIntExact(first)).setMaxResults(Math.toIntExact(count)).getResultList();
    }

    public long count(String text, GlossaryCategory category) {
        TypedQuery<Long> query = entityManager.createQuery(
                "select count(g) from GlossaryEntry g" + where(text, category), Long.class);
        bind(query, text, category);
        return query.getSingleResult();
    }

    public List<GlossaryEntry> findByCategory(GlossaryCategory category) {
        return entityManager
                .createQuery("select g from GlossaryEntry g where g.category = :category order by g.name", GlossaryEntry.class)
                .setParameter("category", category)
                .getResultList();
    }

    public Map<GlossaryCategory, Long> countByCategory() {
        Map<GlossaryCategory, Long> counts = new EnumMap<>(GlossaryCategory.class);
        entityManager
                .createQuery("select g.category, count(g) from GlossaryEntry g group by g.category", Object[].class)
                .getResultList()
                .forEach(row -> counts.put((GlossaryCategory) row[0], (Long) row[1]));
        return counts;
    }

    private static String where(String text, GlossaryCategory category) {
        StringBuilder where = new StringBuilder();
        if (hasText(text)) {
            where.append(" where (lower(g.name) like :text or lower(g.description) like :text)");
        }
        if (category != null) {
            where.append(where.length() == 0 ? " where" : " and").append(" g.category = :category");
        }
        return where.toString();
    }

    private static void bind(TypedQuery<?> query, String text, GlossaryCategory category) {
        if (hasText(text)) {
            query.setParameter("text", "%" + text.trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (category != null) {
            query.setParameter("category", category);
        }
    }

    private static boolean hasText(String text) {
        return text != null && !text.isBlank();
    }
}
