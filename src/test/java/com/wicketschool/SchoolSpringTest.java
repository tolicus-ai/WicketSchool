package com.wicketschool;

import com.wicketschool.config.AppConfig;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Starts the real Spring configuration of the application against a test database.
 * <p>
 * Every test class uses exactly this configuration, so the Spring TestContext framework creates the
 * context (and the database schema) once and shares it between all test classes.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringJUnitConfig(AppConfig.class)
@TestPropertySource(properties = {
        "school.db.file=target/test-data/wicket-school-test.db",
        "school.db.schema=create-drop",
        "school.upload.dir=target/test-data/uploads",
        "school.upload.max-size-kb=64",
        // hashing stays the same algorithm, but much faster
        "school.security.pbkdf2.iterations=1000",
        "school.demo-data.enabled=true"
})
public @interface SchoolSpringTest {
}
