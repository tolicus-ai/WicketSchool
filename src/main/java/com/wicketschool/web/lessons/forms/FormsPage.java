package com.wicketschool.web.lessons.forms;

import com.wicketschool.domain.ContactTopic;
import com.wicketschool.domain.ExperienceLevel;
import com.wicketschool.service.ContactService;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.InlineFeedbackPanel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Button;
import org.apache.wicket.markup.html.form.CheckBox;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.EmailTextField;
import org.apache.wicket.markup.html.form.EnumChoiceRenderer;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.markup.html.form.FormComponentLabel;
import org.apache.wicket.markup.html.form.NumberTextField;
import org.apache.wicket.markup.html.form.Radio;
import org.apache.wicket.markup.html.form.RadioGroup;
import org.apache.wicket.markup.html.form.TextArea;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.ResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.validation.ValidationError;
import org.apache.wicket.validation.validator.StringValidator;

import java.util.List;

/**
 * Lesson 5: a complete form - text, e-mail, number, select, radio buttons, checkboxes and a text
 * area; built-in, custom and form-level validators; per-field and form-level feedback; and finally
 * saving the result to the database through a service.
 */
public class FormsPage extends LessonPage {

    @SpringBean
    private ContactService contactService;

    public FormsPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        Form<ContactForm> form = new Form<>("form", new CompoundPropertyModel<>(new ContactForm())) {
            @Override
            protected void onSubmit() {
                contactService.submit(getModelObject().toSubmission());
                success(getString("form.sent", getModel()));
                setModelObject(new ContactForm()); // start over with an empty form
            }
        };
        add(form);

        // The CompoundPropertyModel binds each component to the property named like its id.
        TextField<String> name = new TextField<>("name");
        name.setRequired(true).add(StringValidator.lengthBetween(2, 60));

        EmailTextField email = new EmailTextField("email"); // adds an EmailAddressValidator itself
        email.setRequired(true);

        DropDownChoice<ContactTopic> topic = new DropDownChoice<>("topic", List.of(ContactTopic.values()),
                new EnumChoiceRenderer<>(this)); // labels from properties: ContactTopic.GENERAL=...
        topic.setRequired(true);

        RadioGroup<ExperienceLevel> experience = new RadioGroup<>("experience");
        experience.setRequired(true);
        experience.add(new ListView<>("levels", List.of(ExperienceLevel.values())) {
            @Override
            protected void populateItem(ListItem<ExperienceLevel> item) {
                Radio<ExperienceLevel> radio = new Radio<>("radio", item.getModel(), experience);
                FormComponentLabel label = new FormComponentLabel("label", radio);
                label.add(new Label("text", new ResourceModel("ExperienceLevel." + item.getModelObject().name())));
                item.add(radio, label);
            }
        });

        NumberTextField<Integer> age = new NumberTextField<>("age", Integer.class);
        age.setMinimum(12).setMaximum(120); // adds a RangeValidator and the HTML min/max attributes

        TextArea<String> message = new TextArea<>("message");
        message.setRequired(true)
                .add(StringValidator.lengthBetween(10, 1000))
                .add(new ForbiddenWordsValidator("spam", "casino"));

        CheckBox newsletter = new CheckBox("newsletter");

        CheckBox acceptTerms = new CheckBox("acceptTerms");
        // IValidator is a functional interface - a lambda is enough for a one-off rule
        acceptTerms.add(validatable -> {
            if (!Boolean.TRUE.equals(validatable.getValue())) {
                validatable.error(new ValidationError().addKey("acceptTerms.required"));
            }
        });

        form.add(name, email, topic, experience, age, message, newsletter, acceptTerms);
        form.add(new BugReportDetailValidator(topic, message));

        // One inline message area per field ...
        for (FormComponent<?> field : List.of(name, email, topic, experience, age, message, acceptTerms)) {
            form.add(new InlineFeedbackPanel(field.getId() + "Feedback", field));
        }
        // ... and one for messages that do not belong to a field (e.g. "Thank you").
        form.add(new BootstrapFeedbackPanel("formFeedback", form)
                .setFilter(feedbackMessage -> !(feedbackMessage.getReporter() instanceof FormComponent)));

        // A second button that skips validation entirely.
        form.add(new Button("reset") {
            @Override
            public void onSubmit() {
                form.setModelObject(new ContactForm());
                form.clearInput();
            }
        }.setDefaultFormProcessing(false));

        ValidationCssBehavior.addTo(form);

        add(new Label("messageCount", () -> contactService.count()));
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{FormsPage.class, ContactForm.class, ForbiddenWordsValidator.class,
                BugReportDetailValidator.class};
    }
}
