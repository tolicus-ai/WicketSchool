package com.wicketschool.web.auth;

import com.wicketschool.TestData;
import com.wicketschool.domain.User;
import com.wicketschool.service.UserService;
import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterPageTest extends AbstractWicketTest {

    @Autowired
    private UserService userService;

    @BeforeEach
    void openPage() {
        tester.startPage(RegisterPage.class);
        tester.assertRenderedPage(RegisterPage.class);
    }

    @Test
    void newAccountIsCreatedAndSignedIn() {
        String username = TestData.uniqueUsername("reg");

        fill(username, "secret-123", "secret-123").submit();

        tester.assertRenderedPage(MemberDashboardPage.class);
        assertThat(session().isSignedIn()).isTrue();
        assertThat(session().getUsername()).isEqualTo(username);
        User user = userService.findByUsername(username).orElseThrow();
        assertThat(user.getDisplayName()).isEqualTo("New Student");
        assertThat(user.isAdmin()).isFalse();
        assertThat(successMessages()).containsExactly("Welcome to Wicket School, New Student! Your account has been created.");
    }

    @Test
    void takenUsernameIsRejectedByTheCustomValidator() {
        fill(TestData.STUDENT, "secret-123", "secret-123").submit();

        tester.assertRenderedPage(RegisterPage.class);
        assertThat(errorMessages()).containsExactly(
                "The username 'student' is already taken. Please choose another one.");
    }

    @Test
    void passwordsMustMatch() {
        fill(TestData.uniqueUsername("reg"), "secret-123", "secret-456").submit();

        assertThat(errorMessages()).singleElement().asString().contains("must be equal");
        assertThat(session().isSignedIn()).isFalse();
    }

    @Test
    void passwordMustBeLongEnough() {
        fill(TestData.uniqueUsername("reg"), "short", "short").submit();

        assertThat(errorMessages()).singleElement().asString().contains("Password").contains("8");
    }

    @Test
    void usernameMayOnlyContainSafeCharacters() {
        fill("bad name!", "secret-123", "secret-123").submit();

        assertThat(errorMessages()).containsExactly(
                "The username may only contain letters, digits, '.', '_' and '-'.");
    }

    @Test
    void passwordsAreClearedFromThePageModelAfterRegistration() {
        String username = TestData.uniqueUsername("reg");
        FormTester form = fill(username, "secret-123", "secret-123");
        @SuppressWarnings("unchecked")
        Form<RegistrationData> registrationForm = (Form<RegistrationData>) form.getForm();

        form.submit();

        assertThat(registrationForm.getModelObject().getPassword()).isNull();
        assertThat(registrationForm.getModelObject().getConfirmPassword()).isNull();
    }

    private FormTester fill(String username, String password, String confirmation) {
        FormTester form = tester.newFormTester("form");
        form.setValue("username", username);
        form.setValue("displayName", "New Student");
        form.setValue("email", "new@example.com");
        form.setValue("password", password);
        form.setValue("confirmPassword", confirmation);
        return form;
    }
}
