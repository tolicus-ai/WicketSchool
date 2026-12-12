package com.wicketschool;

import com.wicketschool.service.DemoDataInitializer;

import java.util.UUID;

/** Shared constants and helpers for tests. */
public final class TestData {

    public static final String ADMIN = DemoDataInitializer.ADMIN_USERNAME;
    public static final String ADMIN_PASSWORD = DemoDataInitializer.ADMIN_PASSWORD;
    public static final String STUDENT = DemoDataInitializer.STUDENT_USERNAME;
    public static final String STUDENT_PASSWORD = DemoDataInitializer.STUDENT_PASSWORD;

    /** The number of glossary entries created by the demo data. */
    public static final int GLOSSARY_SIZE = 55;

    private TestData() {
    }

    /** A username that no other test uses, e.g. {@code user_3f2a9c1d}. */
    public static String uniqueUsername(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }
}
