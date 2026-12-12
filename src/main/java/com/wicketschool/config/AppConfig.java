package com.wicketschool.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;

/**
 * Root of the Spring application context.
 * <p>
 * Spring owns the <em>back end</em> (repositories, services, transactions). Wicket owns the
 * <em>front end</em> (pages, components). The two meet through {@code @SpringBean}: Wicket
 * components ask for Spring beans and receive serializable proxies (see
 * {@link com.wicketschool.WicketApplication}).
 * <p>
 * In production the context is started by Spring's {@code ContextLoaderListener} (see
 * {@code WEB-INF/web.xml}); in tests it is started by the Spring TestContext framework.
 */
@Configuration
@PropertySource("classpath:application.properties")
@ComponentScan(basePackages = {
        "com.wicketschool.repository",
        "com.wicketschool.service"
})
@Import(PersistenceConfig.class)
public class AppConfig {
}
