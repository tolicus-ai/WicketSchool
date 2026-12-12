package com.wicketschool.service;

import com.wicketschool.SchoolSpringTest;
import com.wicketschool.domain.ContactMessage;
import com.wicketschool.domain.ContactTopic;
import com.wicketschool.domain.ExperienceLevel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SchoolSpringTest
@Transactional
class ContactServiceTest {

    @Autowired
    private ContactService contactService;

    @Test
    void storesATrimmedMessage() {
        ContactMessage message = contactService.submit(new ContactSubmission(
                " Ada ", " ada@example.com ", ContactTopic.GENERAL, ExperienceLevel.EXPERT, 36,
                "  Wicket is great!  ", true));

        ContactMessage stored = contactService.findById(message.getId()).orElseThrow();
        assertThat(stored.getName()).isEqualTo("Ada");
        assertThat(stored.getEmail()).isEqualTo("ada@example.com");
        assertThat(stored.getTopic()).isEqualTo(ContactTopic.GENERAL);
        assertThat(stored.getExperience()).isEqualTo(ExperienceLevel.EXPERT);
        assertThat(stored.getAge()).isEqualTo(36);
        assertThat(stored.getMessage()).isEqualTo("Wicket is great!");
        assertThat(stored.isNewsletter()).isTrue();
        assertThat(stored.getCreatedAt()).isNotNull();
    }

    @Test
    void listsNewestFirstAndDeletes() {
        long before = contactService.count();
        ContactMessage first = contactService.submit(submission("first message"));
        ContactMessage second = contactService.submit(submission("second message"));

        assertThat(contactService.count()).isEqualTo(before + 2);
        assertThat(contactService.findNewestFirst()).first().isEqualTo(second);

        contactService.delete(first.getId());

        assertThat(contactService.findById(first.getId())).isEmpty();
        assertThat(contactService.count()).isEqualTo(before + 1);
    }

    @Test
    void deletingAnUnknownMessageIsHarmless() {
        long before = contactService.count();
        contactService.delete(-1L);
        assertThat(contactService.count()).isEqualTo(before);
    }

    private static ContactSubmission submission(String text) {
        return new ContactSubmission("Tester", "test@example.com", ContactTopic.OTHER, ExperienceLevel.BEGINNER,
                null, text, false);
    }
}
