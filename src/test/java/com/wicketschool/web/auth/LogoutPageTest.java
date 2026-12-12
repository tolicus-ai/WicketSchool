package com.wicketschool.web.auth;

import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.HomePage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LogoutPageTest extends AbstractWicketTest {

    @Test
    void signsOutAndConfirms() {
        signInAsStudent();
        tester.startPage(HomePage.class);
        tester.assertVisible("navbar:signedIn");

        tester.clickLink("navbar:signedIn:logout");

        tester.assertRenderedPage(LogoutPage.class);
        tester.assertContains("You have been signed out");
        tester.assertVisible("navbar:anonymous"); // the navigation bar already shows the anonymous state
        assertThat(session().isSignedIn()).isFalse();
    }

    @Test
    void protectedPagesNeedANewSignInAfterLogout() {
        signInAsStudent();
        tester.startPage(LogoutPage.class);

        tester.startPage(MemberDashboardPage.class);

        tester.assertRenderedPage(LoginPage.class);
    }
}
