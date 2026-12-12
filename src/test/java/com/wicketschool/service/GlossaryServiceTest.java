package com.wicketschool.service;

import com.wicketschool.SchoolSpringTest;
import com.wicketschool.TestData;
import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;
import com.wicketschool.repository.Sort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** The glossary is read-only demo data, so these tests need no transaction. */
@SchoolSpringTest
class GlossaryServiceTest {

    @Autowired
    private GlossaryService glossaryService;

    @Test
    void demoDataContainsTheWholeGlossary() {
        assertThat(glossaryService.count()).isEqualTo(TestData.GLOSSARY_SIZE);
    }

    @Test
    void countsPerCategoryAddUp() {
        Map<GlossaryCategory, Long> counts = glossaryService.countByCategory();

        assertThat(counts).containsOnlyKeys(GlossaryCategory.values());
        assertThat(counts.values().stream().mapToLong(Long::longValue).sum()).isEqualTo(TestData.GLOSSARY_SIZE);
        assertThat(counts.get(GlossaryCategory.TESTING)).isEqualTo(3);
    }

    @Test
    void searchMatchesNameOrDescriptionIgnoringCase() {
        List<GlossaryEntry> results = glossaryService.search("MODEL", 100);

        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(entry -> (entry.getName() + entry.getDescription())
                .toLowerCase(Locale.ROOT).contains("model"));
        assertThat(results).extracting(GlossaryEntry::getName).contains("LoadableDetachableModel");
    }

    @Test
    void searchLimitsResultsAndIgnoresBlankQueries() {
        assertThat(glossaryService.search("a", 3)).hasSize(3);
        assertThat(glossaryService.search("  ", 3)).isEmpty();
        assertThat(glossaryService.search(null, 3)).isEmpty();
    }

    @Test
    void filtersByCategoryAndText() {
        assertThat(glossaryService.findByCategory(GlossaryCategory.AJAX))
                .isNotEmpty()
                .allMatch(entry -> entry.getCategory() == GlossaryCategory.AJAX)
                .extracting(GlossaryEntry::getName).isSortedAccordingTo(Comparator.naturalOrder());
        assertThat(glossaryService.count("tester", GlossaryCategory.TESTING)).isEqualTo(3);
        assertThat(glossaryService.count("tester", GlossaryCategory.CORE)).isZero();
        assertThat(glossaryService.findByCategory(null)).isEmpty();
    }

    @Test
    void pagesAreSortedAndDoNotOverlap() {
        List<GlossaryEntry> first = glossaryService.findPage(null, null, 0, 5, Sort.desc("name"));
        List<GlossaryEntry> second = glossaryService.findPage(null, null, 5, 5, Sort.desc("name"));

        assertThat(first).hasSize(5).extracting(GlossaryEntry::getName).isSortedAccordingTo(Comparator.reverseOrder());
        assertThat(second).hasSize(5).doesNotContainAnyElementsOf(first);
    }

    @Test
    void unknownSortPropertiesFallBackToSortingByName() {
        List<GlossaryEntry> entries = glossaryService.findPage(null, null, 0, 100, new Sort("name; drop table x", false));

        assertThat(entries).hasSize(TestData.GLOSSARY_SIZE)
                .extracting(GlossaryEntry::getName).isSortedAccordingTo(Comparator.naturalOrder());
    }

    @Test
    void randomEntryAndLookupById() {
        GlossaryEntry random = glossaryService.random().orElseThrow();

        assertThat(glossaryService.getById(random.getId()).getName()).isEqualTo(random.getName());
        assertThat(glossaryService.findById(-1L)).isEmpty();
    }
}
