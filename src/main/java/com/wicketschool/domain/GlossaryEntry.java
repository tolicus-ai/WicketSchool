package com.wicketschool.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * One term of the Wicket glossary, e.g. "Label" or "LoadableDetachableModel". The glossary is the
 * demo data set behind the repeater, data table and AJAX lessons - so even the demo data teaches
 * something.
 */
@Entity
@Table(name = "glossary_entry")
public class GlossaryEntry extends BaseEntity {

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GlossaryCategory category;

    @Column(nullable = false, length = 200)
    private String className;

    @Column(nullable = false, length = 500)
    private String description;

    protected GlossaryEntry() {
        // for JPA
    }

    public GlossaryEntry(String name, GlossaryCategory category, String className, String description) {
        this.name = name;
        this.category = category;
        this.className = className;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public GlossaryCategory getCategory() {
        return category;
    }

    public String getClassName() {
        return className;
    }

    public String getDescription() {
        return description;
    }
}
