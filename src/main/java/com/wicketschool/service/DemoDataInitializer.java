package com.wicketschool.service;

import com.wicketschool.domain.Role;
import com.wicketschool.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Fills an empty database with demo accounts and the Wicket glossary.
 * <p>
 * {@link SmartInitializingSingleton#afterSingletonsInstantiated()} runs once all beans - including
 * the transactional proxies of the services - are ready, so calling services here is safe.
 */
@Component
public class DemoDataInitializer implements SmartInitializingSingleton {

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";
    public static final String STUDENT_USERNAME = "student";
    public static final String STUDENT_PASSWORD = "student123";

    private static final Logger LOG = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final UserService userService;
    private final GlossaryService glossaryService;
    private final boolean enabled;

    public DemoDataInitializer(UserService userService, GlossaryService glossaryService,
                               @Value("${school.demo-data.enabled:true}") boolean enabled) {
        this.userService = userService;
        this.glossaryService = glossaryService;
        this.enabled = enabled;
    }

    @Override
    public void afterSingletonsInstantiated() {
        if (!enabled) {
            return;
        }
        createDemoAccounts();
        createGlossary();
    }

    private void createDemoAccounts() {
        if (!userService.isUsernameTaken(ADMIN_USERNAME)) {
            User admin = userService.register(ADMIN_USERNAME, "Ada Admin", "admin@example.com", ADMIN_PASSWORD);
            userService.setAdmin(admin.getId(), true);
            LOG.info("Created demo account '{}' with roles {} and {}", ADMIN_USERNAME, Role.USER, Role.ADMIN);
        }
        if (!userService.isUsernameTaken(STUDENT_USERNAME)) {
            userService.register(STUDENT_USERNAME, "Sam Student", "student@example.com", STUDENT_PASSWORD);
            LOG.info("Created demo account '{}'", STUDENT_USERNAME);
        }
    }

    private void createGlossary() {
        if (glossaryService.count() == 0) {
            glossaryService.saveAll(GlossarySeedData.entries());
            LOG.info("Created {} glossary entries", glossaryService.count());
        }
    }
}
