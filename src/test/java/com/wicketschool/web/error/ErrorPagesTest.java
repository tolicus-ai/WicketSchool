package com.wicketschool.web.error;

import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.HomePage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorPagesTest extends AbstractWicketTest {

    @ParameterizedTest
    @CsvSource({
            "com.wicketschool.web.error.AccessDeniedPage,  403, Access denied",
            "com.wicketschool.web.error.NotFoundPage,      404, Page not found",
            "com.wicketschool.web.error.InternalErrorPage, 500, Something went wrong",
            "com.wicketschool.web.error.PageExpiredPage,   410, Page expired"
    })
    @SuppressWarnings("unchecked")
    void errorPagesSendTheirStatusCode(String className, int status, String title) throws ClassNotFoundException {
        Class<? extends ErrorPage> pageClass = (Class<? extends ErrorPage>) Class.forName(className);

        tester.startPage(pageClass);

        tester.assertRenderedPage(pageClass);
        assertThat(tester.getLastResponse().getStatus()).isEqualTo(status);
        tester.assertLabel("title", title);
        tester.assertLabel("status", String.valueOf(status));
        assertThat(tester.getLastRenderedPage().isErrorPage()).isTrue();
    }

    @Test
    void notFoundPageIsMountedForTheServletContainer() {
        tester.executeUrl("error/404");

        tester.assertRenderedPage(NotFoundPage.class);
        assertThat(tester.getLastResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void errorPagesLinkBackHome() {
        tester.startPage(NotFoundPage.class);

        tester.clickLink("home");
        tester.assertRenderedPage(HomePage.class);
    }
}
