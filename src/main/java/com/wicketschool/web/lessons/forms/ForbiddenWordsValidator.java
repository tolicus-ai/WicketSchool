package com.wicketschool.web.lessons.forms;

import org.apache.wicket.validation.IValidatable;
import org.apache.wicket.validation.IValidator;
import org.apache.wicket.validation.ValidationError;

import java.util.List;
import java.util.Locale;

/**
 * A custom field validator: rejects texts containing one of the given words.
 * <p>
 * {@code new ValidationError(this)} uses the simple class name as message key, so the text comes from
 * {@code ForbiddenWordsValidator=...} in a properties file; {@code ${word}} is filled in from the
 * variable set below.
 */
public class ForbiddenWordsValidator implements IValidator<String> {

    private final List<String> forbiddenWords;

    public ForbiddenWordsValidator(String... forbiddenWords) {
        this.forbiddenWords = List.of(forbiddenWords);
    }

    @Override
    public void validate(IValidatable<String> validatable) {
        String text = validatable.getValue().toLowerCase(Locale.ROOT);
        forbiddenWords.stream()
                .filter(word -> text.contains(word.toLowerCase(Locale.ROOT)))
                .findFirst()
                .ifPresent(word -> validatable.error(new ValidationError(this).setVariable("word", word)));
    }
}
