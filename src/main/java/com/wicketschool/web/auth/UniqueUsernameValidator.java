package com.wicketschool.web.auth;

import com.wicketschool.service.UserService;
import org.apache.wicket.validation.IValidatable;
import org.apache.wicket.validation.IValidator;
import org.apache.wicket.validation.ValidationError;

/**
 * A custom validator that asks the database whether a username is still free.
 * <p>
 * The error message is looked up under the key {@code UniqueUsernameValidator} (the simple class
 * name) in the properties files of the page, the application, and so on. {@code ${username}} in the
 * message is replaced by the variable set below.
 * <p>
 * Validators are serialized with their form component. Pass in the {@code @SpringBean} field of a
 * component - that is a serializable proxy - never a raw Spring bean.
 */
public class UniqueUsernameValidator implements IValidator<String> {

    private final UserService userService;

    public UniqueUsernameValidator(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void validate(IValidatable<String> validatable) {
        String username = validatable.getValue();
        if (userService.isUsernameTaken(username)) {
            validatable.error(new ValidationError(this).setVariable("username", username));
        }
    }
}
