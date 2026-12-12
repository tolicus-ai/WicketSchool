package com.wicketschool.web.auth;

import com.wicketschool.TestData;
import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.HomePage;
import com.wicketschool.web.lessons.upload.FileUploadPage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginPageTest extends AbstractWicketTest {

    @Test
    void validCredentialsSignInAndOpenTheDashboard() {
        tester.startPage(LoginPage.class);
        submitLogin(TestData.STUDENT, TestData.STUDENT_PASSWORD);

        tester.assertRenderedPage(MemberDashboardPage.class);
        assertThat(session().isSignedIn()).isTrue();
        assertThat(session().getUsername()).isEqualTo(TestData.STUDENT);
        assertThat(successMessages()).containsExactly("Welcome back, Sam Student!");
    }

    @Test
    void wrongPasswordIsRejectedWithoutRevealingWhy() {
        tester.startPage(LoginPage.class);
        submitLogin(TestData.STUDENT, "wrong-password");

        tester.assertRenderedPage(LoginPage.class);
        assertThat(session().isSignedIn()).isFalse();
        assertThat(errorMessages()).containsExactly("Unknown username or wrong password.");
    }

    @Test
    void unknownUserGetsTheSameMessage() {
        tester.startPage(LoginPage.class);
        submitLogin("nobody-" + System.nanoTime(), "whatever");

        assertThat(errorMessages()).containsExactly("Unknown username or wrong password.");
    }

    @Test
    void bothFieldsAreRequired() {
        tester.startPage(LoginPage.class);
        tester.newFormTester("form").submit();

        assertThat(errorMessages()).containsExactlyInAnyOrder("'Username' is required.", "'Password' is required.");
    }

    @Test
    void afterSignInTheUserReturnsToTheProtectedPageTheyRequested() {
        tester.startPage(FileUploadPage.class);
        tester.assertRenderedPage(LoginPage.class);

        submitLogin(TestData.STUDENT, TestData.STUDENT_PASSWORD);

        tester.assertRenderedPage(FileUploadPage.class);
    }

    @Test
    void signingInReplacesTheSessionId() {
        tester.startPage(HomePage.class);
        tester.getSession().bind(); // make sure there is an HTTP session with an id
        String before = tester.getSession().getId();

        tester.startPage(LoginPage.class);
        submitLogin(TestData.STUDENT, TestData.STUDENT_PASSWORD);

        assertThat(session().isSignedIn()).isTrue();
        assertThat(tester.getSession().getId()).isNotNull().isNotEqualTo(before);
    }

    @Test
    void loginPageIsStateless() {
        tester.startPage(LoginPage.class);

        assertThat(tester.getLastRenderedPage().isPageStateless()).isTrue();
    }

    @Test
    void passwordIsNeverRenderedBack() {
        tester.startPage(LoginPage.class);
        submitLogin(TestData.STUDENT, "my-secret-guess");

        tester.assertContainsNot("my-secret-guess");
    }

    private void submitLogin(String username, String password) {
        FormTester form = tester.newFormTester("form");
        form.setValue("username", username);
        form.setValue("password", password);
        form.submit();
    }
}
