package com.wicketschool.web.lessons.forms;

import com.wicketschool.domain.ContactTopic;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.markup.html.form.validation.AbstractFormValidator;

import java.util.Map;

/**
 * A form validator checks a rule that involves <em>several</em> fields: a bug report needs a more
 * detailed message than other topics.
 * <p>
 * Wicket only runs a form validator when all components returned by
 * {@link #getDependentFormComponents()} passed their own validation, so we can safely read their
 * converted input here.
 */
public class BugReportDetailValidator extends AbstractFormValidator {

    static final int MIN_BUG_REPORT_LENGTH = 30;

    private final FormComponent<ContactTopic> topic;
    private final FormComponent<String> message;

    public BugReportDetailValidator(FormComponent<ContactTopic> topic, FormComponent<String> message) {
        this.topic = topic;
        this.message = message;
    }

    @Override
    public FormComponent<?>[] getDependentFormComponents() {
        return new FormComponent<?>[]{topic, message};
    }

    @Override
    public void validate(Form<?> form) {
        String text = message.getConvertedInput();
        if (topic.getConvertedInput() == ContactTopic.BUG_REPORT
                && (text == null || text.trim().length() < MIN_BUG_REPORT_LENGTH)) {
            // reported on the message field, so that field is highlighted
            error(message, "BugReportDetailValidator", Map.<String, Object>of("min", MIN_BUG_REPORT_LENGTH));
        }
    }
}
