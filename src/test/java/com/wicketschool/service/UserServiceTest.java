package com.wicketschool.service;

import com.wicketschool.SchoolSpringTest;
import com.wicketschool.TestData;
import com.wicketschool.domain.Role;
import com.wicketschool.domain.User;
import com.wicketschool.repository.Sort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Each test runs in a transaction that is rolled back afterwards, so tests never see each other's data. */
@SchoolSpringTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void demoAccountsAreCreatedOnStartup() {
        User admin = userService.findByUsername(TestData.ADMIN).orElseThrow();
        User student = userService.findByUsername(TestData.STUDENT).orElseThrow();

        assertThat(admin.getRoles()).containsExactlyInAnyOrder(Role.USER, Role.ADMIN);
        assertThat(student.getRoles()).containsExactly(Role.USER);
    }

    @Test
    void registeredUsersCanSignIn() {
        userService.register("grace", "Grace Hopper", "grace@example.com", "secret-123");

        assertThat(userService.authenticate("grace", "secret-123")).isPresent();
        assertThat(userService.authenticate("grace", "wrong")).isEmpty();
    }

    @Test
    void unknownUsersCannotSignIn() {
        assertThat(userService.authenticate("nobody", "secret-123")).isEmpty();
        assertThat(userService.authenticate(null, null)).isEmpty();
    }

    @Test
    void registrationTrimsInputAndStoresOnlyAHash() {
        User user = userService.register("  alan ", " Alan Turing ", " alan@example.com ", "enigma-1912");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("alan");
        assertThat(user.getDisplayName()).isEqualTo("Alan Turing");
        assertThat(user.getEmail()).isEqualTo("alan@example.com");
        assertThat(user.getPasswordHash()).startsWith("pbkdf2-sha256$").doesNotContain("enigma-1912");
        assertThat(user.getRoles()).containsExactly(Role.USER);
        assertThat(user.getCreatedAt()).isNotNull();
    }

    @Test
    void usernamesAreUniqueIgnoringCase() {
        assertThat(userService.isUsernameTaken("STUDENT")).isTrue();
        assertThat(userService.authenticate("Student", TestData.STUDENT_PASSWORD)).isPresent();

        assertThatThrownBy(() -> userService.register("Student", "Copy", "copy@example.com", "secret-123"))
                .isInstanceOf(UsernameAlreadyTakenException.class)
                .hasMessageContaining("Student");
    }

    @Test
    void changePasswordRequiresTheCurrentPassword() {
        User user = userService.register("ada", "Ada", "ada@example.com", "first-pass");

        assertThat(userService.changePassword(user.getId(), "wrong", "second-pass")).isFalse();
        assertThat(userService.authenticate("ada", "first-pass")).isPresent();

        assertThat(userService.changePassword(user.getId(), "first-pass", "second-pass")).isTrue();
        assertThat(userService.authenticate("ada", "second-pass")).isPresent();
        assertThat(userService.authenticate("ada", "first-pass")).isEmpty();
    }

    @Test
    void updateProfileChangesNameAndEmail() {
        User user = userService.register("linus", "Linus", "linus@example.com", "secret-123");

        userService.updateProfile(user.getId(), " Linus T. ", "lt@example.com");

        User reloaded = userService.getById(user.getId());
        assertThat(reloaded.getDisplayName()).isEqualTo("Linus T.");
        assertThat(reloaded.getEmail()).isEqualTo("lt@example.com");
    }

    @Test
    void adminRoleCanBeGrantedAndRevoked() {
        User user = userService.register("barbara", "Barbara", "barbara@example.com", "secret-123");

        assertThat(userService.setAdmin(user.getId(), true).isAdmin()).isTrue();
        assertThat(userService.setAdmin(user.getId(), false).isAdmin()).isFalse();
        assertThat(userService.getById(user.getId()).getRoleNames()).containsExactly("USER");
    }

    @Test
    void pagesAreSortedInTheDatabase() {
        userService.register("zed", "Zed", "zed@example.com", "secret-123");

        List<User> ascending = userService.findPage(0, 100, Sort.asc("username"));
        List<User> descending = userService.findPage(0, 100, Sort.desc("username"));

        assertThat(ascending).extracting(User::getUsername).isSortedAccordingTo(Comparator.naturalOrder());
        assertThat(descending).extracting(User::getUsername).isSortedAccordingTo(Comparator.reverseOrder());
        assertThat(userService.findPage(0, 1, Sort.asc("username"))).hasSize(1);
        assertThat(userService.count()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void newestUsersComeFirst() {
        User newest = userService.register("newbie", "Newbie", "new@example.com", "secret-123");

        assertThat(userService.findNewest(1)).extracting(User::getId).containsExactly(newest.getId());
    }
}
