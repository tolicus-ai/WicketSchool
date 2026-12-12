package com.wicketschool.web;

import com.wicketschool.web.base.FrontendResources;
import org.apache.wicket.Application;
import org.springframework.core.SpringVersion;

import java.io.Serializable;
import java.util.List;

/** The libraries this site is built with, with the versions actually found at runtime. */
final class TechnologyStack {

    record Entry(String name, String version, String purpose) implements Serializable {
    }

    private TechnologyStack() {
    }

    static List<Entry> entries() {
        return List.of(
                new Entry("Java", System.getProperty("java.version"), "Language & runtime (compiled for Java 17)"),
                new Entry("Apache Wicket", Application.get().getFrameworkSettings().getVersion(),
                        "Component-based web framework: pages, forms, AJAX, security"),
                new Entry("Spring Framework", SpringVersion.getVersion(),
                        "Dependency injection and declarative transactions"),
                new Entry("Hibernate ORM", org.hibernate.Version.getVersionString(),
                        "JPA provider: maps entities to tables"),
                new Entry("SQLite", "embedded", "Zero-setup database stored in a single file"),
                new Entry("Bootstrap", FrontendResources.version("bootstrap"), "CSS framework for the look & feel"),
                new Entry("JUnit 5 + WicketTester", "test scope", "Unit tests for services and pages"));
    }
}
