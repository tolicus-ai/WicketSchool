package com.wicketschool.service;

import com.wicketschool.domain.ContactTopic;
import com.wicketschool.domain.ExperienceLevel;

/**
 * The data of a submitted contact form, handed from the web layer to {@link ContactService}.
 * An immutable record keeps the service API independent of Wicket form beans.
 */
public record ContactSubmission(
        String name,
        String email,
        ContactTopic topic,
        ExperienceLevel experience,
        Integer age,
        String message,
        boolean newsletter) {
}
