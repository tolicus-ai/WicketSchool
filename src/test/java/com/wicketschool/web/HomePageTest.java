package com.wicketschool.web;

import com.wicketschool.TestData;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.lessons.Lesson;
import com.wicketschool.web.lessons.components.ComponentsPage;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HomePageTest extends AbstractWicketTest {

    @Test
    void rendersAsTheHomePage() {
        tester.startPage(HomePage.class);

        tester.assertRenderedPage(HomePage.class);
        tester.assertNoErrorMessage();
        assertThat(tester.getApplication().getHomePage()).isEqualTo(HomePage.class);
    }

    @Test
    void showsOneCardPerLesson() {
        tester.startPage(HomePage.class);

        ListView<?> lessons = (ListView<?>) tester.getComponentFromLastRenderedPage("lessons");
        assertThat(lessons.getList()).hasSize(Lesson.values().length);
        // assertModelValue compares the model object; assertLabel would compare the escaped HTML ("&amp;")
        tester.assertModelValue("lessons:0:link:title", Lesson.COMPONENTS.getTitle());
        tester.assertBookmarkablePageLink("start", ComponentsPage.class, new PageParameters());
    }

    @Test
    void showsTheTechnologyStackAndDemoAccounts() {
        tester.startPage(HomePage.class);

        tester.assertLabel("stack:1:version", tester.getApplication().getFrameworkSettings().getVersion());
        tester.assertLabel("adminUser", TestData.ADMIN);
        tester.assertLabel("studentPassword", TestData.STUDENT_PASSWORD);
    }

    @Test
    void signInButtonOnlyForAnonymousVisitors() {
        tester.startPage(HomePage.class);
        tester.assertVisible("signIn");
        tester.clickLink("signIn");
        tester.assertRenderedPage(LoginPage.class);

        signInAsStudent();
        tester.startPage(HomePage.class);
        tester.assertInvisible("signIn");
    }

    @Test
    void usesBootstrapFromWebJarsAndOurStylesheet() {
        tester.startPage(HomePage.class);

        tester.assertContains("webjars/bootstrap/\\d+\\.\\d+\\.\\d+/css/bootstrap.min.css");
        tester.assertContains("webjars/bootstrap/\\d+\\.\\d+\\.\\d+/js/bootstrap.bundle.min.js");
        tester.assertContains("school.*\\.css");
    }

    @Test
    void sendsAContentSecurityPolicyThatAllowsBootstrapsDataImages() {
        tester.startPage(HomePage.class);

        String csp = tester.getLastResponse().getHeader("Content-Security-Policy");
        assertThat(csp).contains("script-src").contains("nonce-").contains("data:");
    }
}
