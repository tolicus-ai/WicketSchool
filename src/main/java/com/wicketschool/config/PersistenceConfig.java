package com.wicketschool.config;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.community.dialect.SQLiteDialect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * JPA / Hibernate on top of an SQLite database file.
 * <ul>
 *     <li>{@link DataSource} - SQLite's own data source; SQLite opens files so cheaply that no
 *     connection pool is needed for a site like this one.</li>
 *     <li>{@link LocalContainerEntityManagerFactoryBean} - bootstraps Hibernate as the JPA provider
 *     and scans {@code com.wicketschool.domain} for {@code @Entity} classes (no persistence.xml).</li>
 *     <li>{@link JpaTransactionManager} - makes {@code @Transactional} on services work.</li>
 * </ul>
 */
@Configuration
@EnableTransactionManagement
public class PersistenceConfig {

    @Bean
    public DataSource dataSource(Environment env) {
        Path databaseFile = Path.of(env.getRequiredProperty("school.db.file")).toAbsolutePath();
        createParentDirectory(databaseFile);

        SQLiteConfig sqlite = new SQLiteConfig();
        sqlite.enforceForeignKeys(true);
        sqlite.setBusyTimeout(5_000);                         // wait instead of failing when the file is locked
        sqlite.setJournalMode(SQLiteConfig.JournalMode.WAL);  // readers do not block the writer

        SQLiteDataSource dataSource = new SQLiteDataSource(sqlite);
        dataSource.setUrl("jdbc:sqlite:" + databaseFile);
        return dataSource;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource, Environment env) {
        Map<String, Object> jpaProperties = new HashMap<>();
        jpaProperties.put("hibernate.dialect", SQLiteDialect.class.getName());
        jpaProperties.put("hibernate.hbm2ddl.auto", env.getProperty("school.db.schema", "update"));
        jpaProperties.put("hibernate.show_sql", env.getProperty("school.db.show-sql", "false"));
        jpaProperties.put("hibernate.format_sql", "true");

        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(dataSource);
        factory.setPackagesToScan("com.wicketschool.domain");
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        factory.setJpaPropertyMap(jpaProperties);
        return factory;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    private static void createParentDirectory(Path file) {
        try {
            Files.createDirectories(file.getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create database directory for " + file, e);
        }
    }
}
