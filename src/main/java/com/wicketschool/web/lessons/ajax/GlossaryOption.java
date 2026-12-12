package com.wicketschool.web.lessons.ajax;

import com.wicketschool.domain.GlossaryEntry;

import java.io.Serializable;

/**
 * A tiny, serializable stand-in for a {@link GlossaryEntry} in a select box. The selected value is
 * stored in the page between requests, so it must not be the entity itself.
 */
public record GlossaryOption(Long id, String name) implements Serializable {

    public static GlossaryOption of(GlossaryEntry entry) {
        return new GlossaryOption(entry.getId(), entry.getName());
    }
}
