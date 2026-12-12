package com.wicketschool.domain;

/** Categories of the Wicket glossary used by the repeater, data table and AJAX lessons. */
public enum GlossaryCategory {
    CORE("Core"),
    COMPONENT("Component"),
    MODEL("Model"),
    FORM("Form"),
    REPEATER("Repeater"),
    AJAX("AJAX"),
    SECURITY("Security"),
    TESTING("Testing");

    private final String label;

    GlossaryCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
