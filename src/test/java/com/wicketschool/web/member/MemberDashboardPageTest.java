package com.wicketschool.web.member;

import com.wicketschool.TestData;
import com.wicketschool.service.UserService;
import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class MemberDashboardPageTest extends AbstractWicketTest {

    @Autowired
    private UserService userService;

    private String username;
    private Long userId;

    /** A fresh member per test, so changing the profile or password does not affect other tests. */
    @BeforeEach
    void signInAsNewMember() {
        username = TestData.uniqueUsername("dash");
        userId = userService.register(username, "Dash Board", "dash@example.com", "secret-123").getId();
        signIn(username, "secret-123");
        tester.startPage(MemberDashboardPage.class);
        tester.assertRenderedPage(MemberDashboardPage.class);
    }

    @Test
    void showsTheAccount() {
        tester.assertLabel("welcomeName", "Dash Board");
        tester.assertLabel("username", username);
        tester.assertLabel("email", "dash@example.com");
        tester.assertLabel("roles:0:role", "USER");
        tester.assertLabel("fileCount", "0");
        tester.assertInvisible("adminLink"); // only rendered for administrators
    }

    @Test
    void profileCanBeEdited() {
        FormTester form = tester.newFormTester("profileForm");
        form.setValue("displayName", "Renamed Member");
        form.setValue("email", "renamed@example.com");
        form.submit();

        tester.assertNoErrorMessage();
        assertThat(successMessages()).containsExactly("Your profile has been saved.");
        assertThat(userService.getById(userId).getDisplayName()).isEqualTo("Renamed Member");
        assertThat(session().getDisplayName()).isEqualTo("Renamed Member");
        tester.assertLabel("navbar:signedIn:displayName", "Renamed Member");
    }

    @Test
    void profileRequiresAValidEmail() {
        FormTester form = tester.newFormTester("profileForm");
        form.setValue("email", "nope");
        form.submit();

        assertThat(errorMessages()).singleElement().asString().contains("E-mail");
        assertThat(userService.getById(userId).getEmail()).isEqualTo("dash@example.com");
    }

    @Test
    void passwordChangeNeedsTheCurrentPassword() {
        FormTester form = tester.newFormTester("passwordForm");
        form.setValue("currentPassword", "wrong-one");
        form.setValue("newPassword", "brand-new-1");
        form.setValue("confirmPassword", "brand-new-1");
        form.submit("change");

        assertThat(errorMessages()).containsExactly("The current password is not correct.");
        assertThat(tester.getTagById("pw-current").getAttribute("class")).contains("is-invalid");
        assertThat(userService.authenticate(username, "secret-123")).isPresent();
    }

    @Test
    void passwordCanBeChanged() {
        FormTester form = tester.newFormTester("passwordForm");
        form.setValue("currentPassword", "secret-123");
        form.setValue("newPassword", "brand-new-1");
        form.setValue("confirmPassword", "brand-new-1");
        form.submit("change");

        tester.assertNoErrorMessage();
        assertThat(successMessages()).containsExactly("Your password has been changed.");
        assertThat(userService.authenticate(username, "brand-new-1")).isPresent();
    }

    @Test
    void administratorsSeeTheAdminLink() {
        session().signOut();
        signInAsAdmin();
        tester.startPage(MemberDashboardPage.class);

        tester.assertVisible("adminLink");
        tester.assertLabel("roles:1:role", "ADMIN");
    }
}
