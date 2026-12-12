package com.wicketschool.web.lessons.authorization;

import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.admin.AdminPage;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.error.AccessDeniedPage;
import com.wicketschool.web.lessons.upload.FileUploadPage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Page-level authorization for the three kinds of visitors. */
class AuthorizationTest extends AbstractWicketTest {

    @Test
    void anonymousVisitorsAreSentToTheLoginPage() {
        tester.startPage(MemberDashboardPage.class);
        tester.assertRenderedPage(LoginPage.class);

        tester.startPage(FileUploadPage.class);
        tester.assertRenderedPage(LoginPage.class);

        tester.startPage(AdminPage.class);
        tester.assertRenderedPage(LoginPage.class);
    }

    @Test
    void membersReachMemberPagesButNotTheAdminPage() {
        signInAsStudent();

        tester.startPage(MemberDashboardPage.class);
        tester.assertRenderedPage(MemberDashboardPage.class);

        tester.startPage(FileUploadPage.class);
        tester.assertRenderedPage(FileUploadPage.class);

        // WicketTester re-throws exceptions by default. Here we want the application's exception
        // handling to run, which maps the UnauthorizedInstantiationException to the access denied page.
        tester.setExposeExceptions(false);
        tester.startPage(AdminPage.class);
        tester.assertRenderedPage(AccessDeniedPage.class);
        assertThat(tester.getLastResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void administratorsReachEverything() {
        signInAsAdmin();

        tester.startPage(AdminPage.class);
        tester.assertRenderedPage(AdminPage.class);

        tester.startPage(MemberDashboardPage.class);
        tester.assertRenderedPage(MemberDashboardPage.class);
    }
}
