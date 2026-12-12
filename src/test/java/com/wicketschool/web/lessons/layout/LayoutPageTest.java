package com.wicketschool.web.lessons.layout;

import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.markup.html.panel.Fragment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LayoutPageTest extends AbstractWicketTest {

    @BeforeEach
    void openPage() {
        tester.startPage(LayoutPage.class);
        tester.assertRenderedPage(LayoutPage.class);
    }

    @Test
    void onePanelClassIsUsedThreeTimes() {
        tester.assertComponent("panel1", InfoCardPanel.class);
        tester.assertComponent("panel2", InfoCardPanel.class);
        tester.assertComponent("panel3", InfoCardPanel.class);
        tester.assertLabel("panel1:title", "Java");
        tester.assertLabel("panel3:title", "Reuse");
    }

    @Test
    void fragmentsCanBeSwappedAtRuntime() {
        tester.assertComponent("profile", Fragment.class);
        tester.assertLabel("profile:name", "Ada Lovelace");
        tester.assertNotExists("profile:born");

        tester.clickLink("toggleView");
        tester.assertLabel("profile:born", "10 December 1815, London");
        tester.assertContains("Show compact view");

        tester.clickLink("toggleView");
        tester.assertNotExists("profile:born");
    }

    @Test
    void borderWrapsItsBody() {
        tester.assertComponent("border", CardBorder.class);
        tester.assertContains("I am a CardBorder");
        tester.assertContains("This label was added to the border&#039;s body in Java.");
    }

    @Test
    void enclosureHidesItsMarkupTogetherWithTheChild() {
        tester.assertContains("<strong>Tip:</strong>");

        tester.clickLink("toggleTip");

        tester.assertInvisible("tip");
        tester.assertContainsNot("<strong>Tip:</strong>");
        tester.assertContains("Show the tip");
    }

    @Test
    void wicketTagsAreStrippedFromTheOutput() {
        tester.assertContainsNot("<wicket:panel>");
        tester.assertContainsNot("<wicket:extend>");
        tester.assertContainsNot("<wicket:fragment");
    }
}
