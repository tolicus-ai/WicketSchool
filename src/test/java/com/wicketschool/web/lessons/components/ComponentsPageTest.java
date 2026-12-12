package com.wicketschool.web.lessons.components;

import com.wicketschool.web.AbstractWicketTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ComponentsPageTest extends AbstractWicketTest {

    @BeforeEach
    void openPage() {
        tester.startPage(ComponentsPage.class);
        tester.assertRenderedPage(ComponentsPage.class);
    }

    @Test
    void labelRendersItsText() {
        tester.assertLabel("greeting", "Hello, Wicket!");
    }

    @Test
    void differentModelsFeedTheLabels() {
        tester.assertLabel("staticModel", "I am a String stored in a Model.");
        tester.assertLabel("methodReference", "Grace Hopper");
        tester.assertLabel("propertyModel", "Arlington");
        tester.assertContains("\\d{2}:\\d{2}:\\d{2}"); // the lambda model renders the current time
    }

    @Test
    void compoundPropertyModelBindsChildrenByTheirIds() {
        tester.assertLabel("personCard:name", "Grace Hopper");
        tester.assertLabel("personCard:email", "grace@example.com");
        tester.assertLabel("personCard:city", "Arlington");
    }

    @Test
    void linkChangesThePageState() {
        tester.assertLabel("clicks", "0");
        tester.assertDisabled("reset");
        tester.assertInvisible("bonus");

        tester.clickLink("increment");
        tester.clickLink("increment");
        tester.assertLabel("clicks", "2");
        tester.assertEnabled("reset");
        tester.assertInvisible("bonus");

        tester.clickLink("increment");
        tester.assertLabel("clicks", "3");
        tester.assertVisible("bonus");

        tester.clickLink("reset");
        tester.assertLabel("clicks", "0");
        tester.assertInvisible("bonus");
    }

    @Test
    void htmlInModelsIsEscaped() {
        tester.assertContains("&lt;script&gt;alert\\(&#039;Gotcha!&#039;\\)&lt;/script&gt;");
        tester.assertContainsNot("<script>alert");
    }

    @Test
    void imageAndExternalLink() {
        tester.assertContains("logo.*\\.svg");
        tester.assertContains("href=\"https://wicket.apache.org\"");
    }
}
