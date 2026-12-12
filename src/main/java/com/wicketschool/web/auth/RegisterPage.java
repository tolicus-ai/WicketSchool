package com.wicketschool.web.auth;

import com.wicketschool.service.UserService;
import com.wicketschool.service.UsernameAlreadyTakenException;
import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.base.BasePage;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.SourceCodePanel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.markup.html.form.EmailTextField;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.PasswordTextField;
import org.apache.wicket.markup.html.form.RequiredTextField;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.form.validation.EqualPasswordInputValidator;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.validation.validator.PatternValidator;
import org.apache.wicket.validation.validator.StringValidator;

/**
 * Account registration: a form with built-in validators, a custom validator that queries the
 * database and a form-level validator comparing the two password fields.
 */
public class RegisterPage extends BasePage {

    @SpringBean
    private UserService userService;

    public RegisterPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        Form<RegistrationData> form = new Form<>("form", new CompoundPropertyModel<>(new RegistrationData())) {
            @Override
            protected void onSubmit() {
                register(getModelObject());
            }
        };

        TextField<String> username = new RequiredTextField<>("username");
        username.add(StringValidator.lengthBetween(3, 40));
        username.add(new PatternValidator("[A-Za-z0-9_.-]+"));
        username.add(new UniqueUsernameValidator(userService));
        form.add(username);

        form.add(new RequiredTextField<String>("displayName").add(StringValidator.maximumLength(80)));
        form.add(new EmailTextField("email").setRequired(true).add(StringValidator.maximumLength(120)));

        PasswordTextField password = new PasswordTextField("password"); // required by default
        password.add(StringValidator.minimumLength(8));
        PasswordTextField confirmPassword = new PasswordTextField("confirmPassword");
        form.add(password, confirmPassword);
        // runs only after both fields are individually valid
        form.add(new EqualPasswordInputValidator(password, confirmPassword));

        form.add(new BootstrapFeedbackPanel("feedback", form));
        add(ValidationCssBehavior.addTo(form));

        add(new BookmarkablePageLink<Void>("login", LoginPage.class));
        add(new SourceCodePanel("source", RegisterPage.class, UniqueUsernameValidator.class));
    }

    private void register(RegistrationData data) {
        try {
            userService.register(data.getUsername(), data.getDisplayName(), data.getEmail(), data.getPassword());
        } catch (UsernameAlreadyTakenException e) {
            // Somebody registered the same name between validation and submit.
            error(getString("UniqueUsernameValidator", () -> data));
            return;
        }
        SchoolSession session = SchoolSession.get();
        session.signIn(data.getUsername(), data.getPassword());
        session.replaceSession(); // new session id after signing in (session fixation protection)
        data.clearPasswords();
        session.success(getString("register.success", () -> session));
        setResponsePage(MemberDashboardPage.class);
    }

    @Override
    protected String getPageTitle() {
        return "Register";
    }
}
