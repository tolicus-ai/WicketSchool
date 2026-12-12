package com.wicketschool.repository;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SortTest {

    private static final Set<String> ALLOWED = Set.of("name", "createdAt");

    @Test
    void buildsAnOrderByClauseForAllowedProperties() {
        assertThat(Sort.toOrderBy(Sort.asc("name"), "u", ALLOWED, "name")).isEqualTo(" order by u.name asc");
        assertThat(Sort.toOrderBy(Sort.desc("createdAt"), "u", ALLOWED, "name")).isEqualTo(" order by u.createdAt desc");
    }

    @Test
    void fallsBackToTheDefaultForUnknownOrMissingProperties() {
        assertThat(Sort.toOrderBy(Sort.desc("password"), "u", ALLOWED, "name")).isEqualTo(" order by u.name asc");
        assertThat(Sort.toOrderBy(Sort.asc("name; drop table app_user"), "u", ALLOWED, "name"))
                .isEqualTo(" order by u.name asc");
        assertThat(Sort.toOrderBy(null, "u", ALLOWED, "name")).isEqualTo(" order by u.name asc");
    }
}
