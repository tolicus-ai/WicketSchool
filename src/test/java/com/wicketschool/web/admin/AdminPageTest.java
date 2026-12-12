package com.wicketschool.web.admin;

import com.wicketschool.TestData;
import com.wicketschool.domain.ContactMessage;
import com.wicketschool.domain.ContactTopic;
import com.wicketschool.domain.ExperienceLevel;
import com.wicketschool.domain.User;
import com.wicketschool.service.ContactService;
import com.wicketschool.service.ContactSubmission;
import com.wicketschool.service.UserService;
import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.extensions.markup.html.repeater.data.table.DataTable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class AdminPageTest extends AbstractWicketTest {

    @Autowired
    private UserService userService;

    @Autowired
    private ContactService contactService;

    @Test
    void showsStatisticsAndTheUserTable() {
        signInAsAdmin();
        tester.startPage(AdminPage.class);

        tester.assertLabel("statistics:userCount", String.valueOf(userService.count()));
        tester.assertLabel("statistics:glossaryCount", String.valueOf(TestData.GLOSSARY_SIZE));
        DataTable<?, ?> users = (DataTable<?, ?>) tester.getComponentFromLastRenderedPage("users");
        assertThat(users.getRowCount()).isEqualTo(userService.count());
        tester.assertContains(">student<");
    }

    @Test
    void adminRoleCanBeToggledWithAjax() {
        // "aaa_" sorts before the demo accounts, so the new user is on the first page of the table
        User user = userService.register(TestData.uniqueUsername("aaa"), "Toggle Me", "t@example.com", "secret-123");
        signInAsAdmin();
        tester.startPage(AdminPage.class);

        tester.clickLink(toggleLinkFor(user.getId()).getPageRelativePath(), true);

        assertThat(userService.getById(user.getId()).isAdmin()).isTrue();
        tester.assertComponentOnAjaxResponse("users");
        tester.assertComponentOnAjaxResponse("statistics");

        tester.clickLink(toggleLinkFor(user.getId()).getPageRelativePath(), true);
        assertThat(userService.getById(user.getId()).isAdmin()).isFalse();
    }

    @Test
    void administratorsCannotRevokeTheirOwnRole() {
        signInAsAdmin();
        tester.startPage(AdminPage.class);

        Long adminId = session().requireUserId();
        assertThat(toggleLinkFor(adminId).isEnabledInHierarchy()).isFalse();
    }

    @Test
    void contactMessagesCanBeDeleted() {
        ContactMessage message = contactService.submit(new ContactSubmission("Admin Test", "a@example.com",
                ContactTopic.OTHER, ExperienceLevel.BEGINNER, null, "Please delete me", false));
        signInAsAdmin();
        tester.startPage(AdminPage.class);
        tester.assertLabel("messages:message:0:text", "Please delete me"); // newest first

        tester.clickLink("messages:message:0:delete", true);

        assertThat(contactService.findById(message.getId())).isEmpty();
        tester.assertComponentOnAjaxResponse("messages");
    }

    @SuppressWarnings("unchecked")
    private AjaxLink<User> toggleLinkFor(Long userId) {
        return find(tester.getLastRenderedPage(), AjaxLink.class,
                link -> link.getDefaultModelObject() instanceof User user && Objects.equals(user.getId(), userId))
                .orElseThrow(() -> new AssertionError("No admin toggle for user " + userId));
    }
}
