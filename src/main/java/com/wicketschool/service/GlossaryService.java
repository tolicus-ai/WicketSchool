package com.wicketschool.service;

import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;
import com.wicketschool.repository.GlossaryRepository;
import com.wicketschool.repository.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/** Read access to the Wicket glossary (plus bulk insert for the demo data). */
@Service
@Transactional(readOnly = true)
public class GlossaryService {

    private final GlossaryRepository glossary;

    public GlossaryService(GlossaryRepository glossary) {
        this.glossary = glossary;
    }

    public List<GlossaryEntry> findPage(String text, GlossaryCategory category, long first, long count, Sort sort) {
        return glossary.findPage(text, category, first, count, sort);
    }

    public long count(String text, GlossaryCategory category) {
        return glossary.count(text, category);
    }

    public long count() {
        return glossary.count();
    }

    /** Quick search for the AJAX live search: the first {@code max} matches by name. */
    public List<GlossaryEntry> search(String text, int max) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return glossary.findPage(text, null, 0, max, Sort.asc("name"));
    }

    public List<GlossaryEntry> findByCategory(GlossaryCategory category) {
        return category == null ? List.of() : glossary.findByCategory(category);
    }

    public Map<GlossaryCategory, Long> countByCategory() {
        return glossary.countByCategory();
    }

    /** A randomly chosen entry, or empty if the glossary is empty. */
    public Optional<GlossaryEntry> random() {
        long count = glossary.count();
        if (count == 0) {
            return Optional.empty();
        }
        long index = ThreadLocalRandom.current().nextLong(count);
        return glossary.findPage(null, null, index, 1, Sort.asc("name")).stream().findFirst();
    }

    public Optional<GlossaryEntry> findById(Long id) {
        return glossary.findById(id);
    }

    public GlossaryEntry getById(Long id) {
        return glossary.findById(id).orElseThrow(() -> new NoSuchElementException("No glossary entry " + id));
    }

    @Transactional
    public void saveAll(Collection<GlossaryEntry> entries) {
        entries.forEach(glossary::save);
    }
}
