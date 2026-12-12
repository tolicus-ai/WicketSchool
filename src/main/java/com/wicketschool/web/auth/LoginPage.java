package com.wicketschool.web.auth;

import com.wicketschool.service.DemoDataInitializer;
import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.base.BasePage;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.SourceCodePanel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.RestartResponseAtInterceptPageException;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.PasswordTextField;
import org.apache.wicket.markup.html.form.RequiredTextField;
import org.apache.wicket.markup.html.form.StatelessForm;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.model.LambdaModel;
import org.apache.wicket.request.Url;
import org.apache.wicket.request.flow.RedirectToUrlException;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * The sign-in page. {@code WicketApplication#getSignInPageClass()} names it, so Wicket redirects
 * here whenever an anonymous visitor opens a page that requires a role.
 * <p>
 * The form is a {@link StatelessForm}: showing the login page does not create a server-side
 * session - important for a page that every visitor and every bot may load.
 */
public class LoginPage extends BasePage {

    private String username;
    private String password;

    public LoginPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        StatelessForm<Void> form = new StatelessForm<>("form") {
            @Override
            protected void onSubmit() {
                signIn();
            }
        };
        form.add(new RequiredTextField<>("username", LambdaModel.of(() -> username, value -> username = value)));
        form.add(new PasswordTextField("password", LambdaModel.of(() -> password, value -> password = value)));
        form.add(new BootstrapFeedbackPanel("feedback", form));
        add(ValidationCssBehavior.addTo(form));

        add(new BookmarkablePageLink<Void>("register", RegisterPage.class));
        add(new Label("adminUser", DemoDataInitializer.ADMIN_USERNAME));
        add(new Label("adminPassword", DemoDataInitializer.ADMIN_PASSWORD));
        add(new Label("studentUser", DemoDataInitializer.STUDENT_USERNAME));
        add(new Label("studentPassword", DemoDataInitializer.STUDENT_PASSWORD));
        add(new SourceCodePanel("source", LoginPage.class, SchoolSession.class));
    }

    private void signIn() {
        SchoolSession session = SchoolSession.get();
        boolean signedIn = session.signIn(username, password);
        password = null; // never keep a password in a page longer than necessary
        if (!signedIn) {
            error(getString("login.failed"));
            return;
        }
        // The protected page that sent the user here (if any). Read it now: replacing the
        // session below also forgets it.
        Url originalUrl = RestartResponseAtInterceptPageException.getOriginalUrl();

        // A new session id after signing in defeats session fixation attacks.
        session.replaceSession();
        session.success(getString("login.welcome", () -> session));

        if (originalUrl != null) {
            // what continueToOriginalDestination() would do, had the session not been replaced
            throw new RedirectToUrlException(getRequestCycle().getUrlRenderer().renderUrl(originalUrl));
        }
        setResponsePage(MemberDashboardPage.class);
    }

    @Override
    protected String getPageTitle() {
        return "Sign in";
    }
}
