package com.wicketschool.web.base;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Guards the WebJar URLs: if somebody changes a version in pom.xml, the files must still be found
 * on the classpath, exactly where the servlet container will serve them from.
 */
class FrontendResourcesTest {

    @Test
    void versionsAreFilledInByTheMavenBuild() {
        assertThat(FrontendResources.version("bootstrap")).matches("\\d+\\.\\d+\\.\\d+");
        assertThat(FrontendResources.version("bootstrap-icons")).matches("\\d+\\.\\d+\\.\\d+");
    }

    @Test
    void webJarFilesExistOnTheClasspath() {
        assertWebJarFileExists("bootstrap", "css/bootstrap.min.css");
        assertWebJarFileExists("bootstrap", "js/bootstrap.bundle.min.js");
        assertWebJarFileExists("bootstrap-icons", "font/bootstrap-icons.min.css");
    }

    @Test
    void unknownLibrariesAreReported() {
        assertThatThrownBy(() -> FrontendResources.version("jquery-ui")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ownStylesheetIsPackagedNextToTheClass() {
        assertThat(FrontendResources.class.getResource("school.css")).isNotNull();
    }

    private static void assertWebJarFileExists(String library, String file) {
        String path = "/META-INF/resources/" + FrontendResources.webjar(library, file);
        assertThat(FrontendResources.class.getResource(path)).as(path).isNotNull();
    }
}
