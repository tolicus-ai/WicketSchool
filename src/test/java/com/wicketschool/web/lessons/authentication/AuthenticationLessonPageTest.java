package com.wicketschool.web.lessons.authentication;

import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.auth.LoginPage;
import org.junit.jupiter.api.Test;

class AuthenticationLessonPageTest extends AbstractWicketTest {

    @Test
    void anonymousVisitorsAreInvitedToSignIn() {
        tester.startPage(AuthenticationLessonPage.class);

        tester.assertVisible("anonymous");
        tester.assertInvisible("signedIn");
        tester.assertLabel("sessionClass", "SchoolSession");

        tester.clickLink("anonymous:login");
        tester.assertRenderedPage(LoginPage.class);
    }

    @Test
    void signedInUsersSeeTheirSession() {
        signInAsAdmin();
        tester.startPage(AuthenticationLessonPage.class);

        tester.assertInvisible("anonymous");
        tester.assertVisible("signedIn");
        tester.assertLabel("signedIn:username", "admin");
        tester.assertLabel("signedIn:displayName", "Ada Admin");
        tester.assertContains("ADMIN");
    }
}
