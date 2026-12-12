package com.wicketschool.web.lessons.authorization;

import com.wicketschool.web.AbstractWicketTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Component-level authorization on the lesson page.
 * <p>
 * The page also shows the source of {@code AdminOnlyPanel.html} (escaped), so the tests look for the
 * panel's real, unescaped markup rather than for its text.
 */
class AuthorizationLessonPageTest extends AbstractWicketTest {

    private static final String ADMIN_PANEL_MARKUP = "<div class=\"alert alert-danger mb-0\">";

    @Test
    void anonymousVisitorsSeeNeitherAdminContentNorAnEnabledMembersButton() {
        tester.startPage(AuthorizationLessonPage.class);

        tester.assertLabel("status", "anonymous");
        tester.assertLabel("memberOutcome", "redirect to the sign-in page");
        tester.assertInvisible("adminOnly");          // @AuthorizeAction(RENDER, ADMIN)
        tester.assertDisabled("membersButton");       // MetaDataRoleAuthorizationStrategy, ENABLE, USER
        tester.assertInvisible("adminHint");
        tester.assertContainsNot(ADMIN_PANEL_MARKUP);
    }

    @Test
    void membersCanUseTheMembersButton() {
        signInAsStudent();
        tester.startPage(AuthorizationLessonPage.class);

        tester.assertLabel("hasUser", "yes");
        tester.assertLabel("hasAdmin", "no");
        tester.assertLabel("adminOutcome", "Access denied page (HTTP 403)");
        tester.assertInvisible("adminOnly");
        tester.assertEnabled("membersButton");

        tester.clickLink("membersButton");
        assertThat(successMessages()).singleElement().asString().startsWith("You clicked a button that only members");
    }

    @Test
    void administratorsSeeTheAdminOnlyPanel() {
        signInAsAdmin();
        tester.startPage(AuthorizationLessonPage.class);

        tester.assertLabel("hasAdmin", "yes");
        tester.assertLabel("adminOutcome", "the page is shown");
        tester.assertVisible("adminOnly");
        tester.assertVisible("adminHint");
        tester.assertContains(ADMIN_PANEL_MARKUP);
    }
}
