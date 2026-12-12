package com.wicketschool.web.lessons.forms;

import com.wicketschool.domain.ContactMessage;
import com.wicketschool.domain.ContactTopic;
import com.wicketschool.service.ContactService;
import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class FormsPageTest extends AbstractWicketTest {

    private static final int BUG_REPORT = ContactTopic.BUG_REPORT.ordinal();

    @Autowired
    private ContactService contactService;

    @BeforeEach
    void openPage() {
        tester.startPage(FormsPage.class);
        tester.assertRenderedPage(FormsPage.class);
    }

    @Test
    void validMessageIsStoredInTheDatabase() {
        long before = contactService.count();

        FormTester form = validForm();
        form.submit();

        tester.assertNoErrorMessage();
        assertThat(successMessages()).containsExactly("Thank you, Ada Lovelace! Your message has been stored in the database.");
        assertThat(contactService.count()).isEqualTo(before + 1);
        ContactMessage stored = contactService.findNewestFirst().get(0);
        assertThat(stored.getName()).isEqualTo("Ada Lovelace");
        assertThat(stored.getTopic()).isEqualTo(ContactTopic.LESSON_FEEDBACK);
        assertThat(stored.getAge()).isEqualTo(36);
        assertThat(stored.isNewsletter()).isTrue();
    }

    @Test
    void formIsEmptyAgainAfterASuccessfulSubmit() {
        validForm().submit();

        ContactForm bean = formBean();
        assertThat(bean.getName()).isNull();
        assertThat(bean.getMessage()).isNull();
    }

    @Test
    void emptyFormReportsEveryRequiredField() {
        long before = contactService.count();

        tester.newFormTester("form").submit();

        assertThat(errorMessages()).contains(
                "Please tell us your name.",          // field-specific override in FormsPage.properties
                "'E-mail' is required.",              // Wicket's default message with our label
                "'Topic' is required.",
                "'Message' is required.",
                "Please accept the terms to send the message.");
        assertThat(contactService.count()).isEqualTo(before);
    }

    @Test
    void invalidFieldsAreMarkedForBootstrap() {
        tester.newFormTester("form").submit();

        // stripWicketTags(true) also removes wicket:id attributes, so look the tag up by its HTML id
        TagTester name = tester.getTagById("cf-name");
        assertThat(name.getAttribute("class")).contains("form-control").contains("is-invalid");
        tester.assertContains("invalid-feedback");
    }

    @Test
    void rejectsAnInvalidEmailAddress() {
        FormTester form = validForm();
        form.setValue("email", "not-an-address");
        form.submit();

        assertThat(errorMessages()).singleElement().asString().contains("E-mail").contains("not a valid email address");
    }

    @Test
    void ageMustBeInRange() {
        FormTester form = validForm();
        form.setValue("age", "200");
        form.submit();

        assertThat(errorMessages()).singleElement().asString().contains("Age").contains("12").contains("120");
    }

    @Test
    void ageMustBeANumber() {
        FormTester form = validForm();
        form.setValue("age", "old");
        form.submit();

        assertThat(errorMessages()).singleElement().asString().contains("Age");
    }

    @Test
    void customValidatorRejectsForbiddenWords() {
        FormTester form = validForm();
        form.setValue("message", "Please visit my CASINO website now");
        form.submit();

        assertThat(errorMessages()).containsExactly("Please do not use the word 'casino' in your Message.");
    }

    @Test
    void formValidatorRequiresDetailedBugReports() {
        FormTester form = validForm();
        form.select("topic", BUG_REPORT);
        form.setValue("message", "It does not work.");
        form.submit();

        assertThat(errorMessages()).singleElement().asString().startsWith("Bug reports need a message of at least 30");

        form = validForm();
        form.select("topic", BUG_REPORT);
        form.setValue("message", "The pager on lesson 4 stays on page 1 after clicking next.");
        form.submit();
        tester.assertNoErrorMessage();
    }

    @Test
    void termsMustBeAccepted() {
        FormTester form = validForm();
        form.setValue("acceptTerms", false);
        form.submit();

        assertThat(errorMessages()).containsExactly("Please accept the terms to send the message.");
    }

    @Test
    void resetButtonSkipsValidationAndClearsTheForm() {
        FormTester form = tester.newFormTester("form");
        form.setValue("name", "Half filled");
        form.submit("reset");

        tester.assertNoErrorMessage();
        assertThat(formBean().getName()).isNull();
    }

    @Test
    void topicLabelsComeFromTheApplicationProperties() {
        tester.assertContains("Feedback on a lesson");
        tester.assertContains("-- choose a topic --");
        tester.assertContains("Intermediate");
    }

    private FormTester validForm() {
        FormTester form = tester.newFormTester("form");
        form.setValue("name", "Ada Lovelace");
        form.setValue("email", "ada@example.com");
        form.select("topic", ContactTopic.LESSON_FEEDBACK.ordinal());
        form.select("experience", 2);
        form.setValue("age", "36");
        form.setValue("message", "The forms lesson was really helpful!");
        form.setValue("newsletter", true);
        form.setValue("acceptTerms", true);
        return form;
    }

    @SuppressWarnings("unchecked")
    private ContactForm formBean() {
        return ((Form<ContactForm>) tester.getComponentFromLastRenderedPage("form")).getModelObject();
    }
}
