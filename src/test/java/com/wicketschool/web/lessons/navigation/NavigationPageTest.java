package com.wicketschool.web.lessons.navigation;

import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.HomePage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NavigationPageTest extends AbstractWicketTest {

    @BeforeEach
    void openPage() {
        tester.startPage(NavigationPage.class);
        tester.assertRenderedPage(NavigationPage.class);
    }

    @Test
    void bookmarkableLinksCarryPageParameters() {
        tester.assertBookmarkablePageLink("homeLink", HomePage.class, new PageParameters());
        tester.assertBookmarkablePageLink("greetAda", GreetingPage.class, new PageParameters().set("name", "Ada"));
        tester.assertLabel("adaUrl", "/lessons/greeting/Ada");
        tester.assertLabel("linusUrl", "/lessons/greeting/Linus?mood=curious");

        tester.clickLink("greetLinus");
        tester.assertRenderedPage(GreetingPage.class);
        tester.assertLabel("name", "Linus");
        tester.assertLabel("mood", "curious");
        tester.assertVisible("parameters");
    }

    @Test
    void formRedirectsToABookmarkablePage() {
        FormTester form = tester.newFormTester("greetForm");
        form.setValue("name", "Bob");
        form.submit();

        tester.assertRenderedPage(GreetingPage.class);
        tester.assertLabel("name", "Bob");
        assertThat(tester.getLastRenderedPage().getPageParameters().get("name").toString()).isEqualTo("Bob");
    }

    @Test
    void formRequiresAName() {
        tester.newFormTester("greetForm").submit();

        tester.assertRenderedPage(NavigationPage.class);
        assertThat(errorMessages()).hasSize(1);
    }

    @Test
    void statefulNavigationReturnsToTheSamePageInstance() {
        tester.clickLink("openWithObject");
        tester.assertRenderedPage(GreetingPage.class);
        tester.assertLabel("name", "Visitor #1");
        tester.assertVisible("createdFromJava");
        tester.assertInvisible("lesson");

        tester.clickLink("back");
        tester.assertRenderedPage(NavigationPage.class);
        tester.assertLabel("visits", "1"); // the state of the original instance survived
    }

    @Test
    void greetingPageWithoutParametersGreetsAStranger() {
        tester.startPage(GreetingPage.class);

        tester.assertLabel("name", "stranger");
        tester.assertInvisible("mood");
        tester.assertInvisible("parameters");
        tester.assertInvisible("back");
        tester.assertVisible("lesson");
    }

    @Test
    void greetingPageEscapesTheName() {
        tester.startPage(GreetingPage.class, new PageParameters().set("name", "<b>Eve</b>"));

        tester.assertContains("&lt;b&gt;Eve&lt;/b&gt;");
        tester.assertContainsNot("<b>Eve</b>");
    }
}
