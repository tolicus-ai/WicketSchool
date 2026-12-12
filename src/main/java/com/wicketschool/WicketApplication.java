package com.wicketschool;

import com.wicketschool.web.HomePage;
import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.admin.AdminPage;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.auth.LogoutPage;
import com.wicketschool.web.auth.RegisterPage;
import com.wicketschool.web.error.AccessDeniedPage;
import com.wicketschool.web.error.InternalErrorPage;
import com.wicketschool.web.error.NotFoundPage;
import com.wicketschool.web.error.PageExpiredPage;
import com.wicketschool.web.lessons.Lesson;
import com.wicketschool.web.lessons.navigation.GreetingPage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.Page;
import org.apache.wicket.authroles.authentication.AbstractAuthenticatedWebSession;
import org.apache.wicket.authroles.authentication.AuthenticatedWebApplication;
import org.apache.wicket.csp.CSPDirective;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.protocol.http.FetchMetadataResourceIsolationPolicy;
import org.apache.wicket.protocol.http.OriginResourceIsolationPolicy;
import org.apache.wicket.protocol.http.ResourceIsolationRequestCycleListener;
import org.apache.wicket.protocol.http.ResourceIsolationRequestCycleListener.CsrfAction;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.spring.injection.annot.SpringComponentInjector;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.util.Objects;

/**
 * The Wicket application: one instance per web application, created by the {@code WicketFilter}
 * configured in {@code WEB-INF/web.xml}.
 * <p>
 * Extending {@link AuthenticatedWebApplication} (module wicket-auth-roles) gives us:
 * <ul>
 *     <li>a custom session class that knows who is signed in ({@link SchoolSession});</li>
 *     <li>a sign-in page Wicket redirects to when an anonymous user opens a protected page;</li>
 *     <li>role-based authorization through annotations such as {@code @AuthorizeInstantiation}.</li>
 * </ul>
 */
public class WicketApplication extends AuthenticatedWebApplication {

    /** Path pattern of the greeting page; {@code ${name}} becomes a named page parameter. */
    public static final String GREETING_PATH = "/lessons/greeting/${name}";

    private ApplicationContext springContext;

    /** Used by the servlet container: the Spring context is looked up in the ServletContext. */
    public WicketApplication() {
    }

    /** Used by tests: run the application against an explicitly provided Spring context. */
    public WicketApplication(ApplicationContext springContext) {
        this.springContext = Objects.requireNonNull(springContext, "springContext");
    }

    public static WicketApplication get() {
        return (WicketApplication) WebApplication.get();
    }

    @Override
    public Class<? extends Page> getHomePage() {
        return HomePage.class;
    }

    @Override
    protected Class<? extends AbstractAuthenticatedWebSession> getWebSessionClass() {
        return SchoolSession.class;
    }

    @Override
    protected Class<? extends WebPage> getSignInPageClass() {
        return LoginPage.class;
    }

    @Override
    protected void init() {
        super.init();
        enableSpringInjection();
        configureMarkup();
        configureSecurity();
        configureErrorPages();
        mountPages();
    }

    /**
     * Every component created from now on is scanned for {@code @SpringBean} fields, which are
     * filled with lazy, serializable proxies to the Spring beans.
     */
    private void enableSpringInjection() {
        if (springContext == null) {
            springContext = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        }
        getComponentInstantiationListeners().add(new SpringComponentInjector(this, springContext));
    }

    private void configureMarkup() {
        // Remove <wicket:panel>, <wicket:container>, ... from the output, so Bootstrap's
        // child selectors (".row > .col", ".list-group > a", ...) see the HTML they expect.
        getMarkupSettings().setStripWicketTags(true);
        getMarkupSettings().setDefaultMarkupEncoding("UTF-8");
        getRequestCycleSettings().setResponseRequestEncoding("UTF-8");
    }

    private void configureSecurity() {
        // Wicket sends a strict Content-Security-Policy by default: inline scripts and styles are
        // blocked, Wicket's own header contributions carry a nonce. Bootstrap's CSS embeds a few
        // SVG icons as data: URLs (select arrows, check marks), so we allow those images.
        getCspSettings().blocking().add(CSPDirective.IMG_SRC, "data:");

        // CSRF protection: reject cross-site requests based on the Sec-Fetch-* and Origin headers
        // that browsers send. Requests without such headers (very old browsers, tests) are allowed.
        getRequestCycleListeners().add(new ResourceIsolationRequestCycleListener(
                new FetchMetadataResourceIsolationPolicy(),
                new OriginResourceIsolationPolicy())
                .setUnknownOutcomeAction(CsrfAction.ALLOW));
    }

    private void configureErrorPages() {
        getApplicationSettings().setAccessDeniedPage(AccessDeniedPage.class);
        getApplicationSettings().setPageExpiredErrorPage(PageExpiredPage.class);
        // Used in DEPLOYMENT mode. In DEVELOPMENT mode Wicket shows a detailed exception page instead.
        getApplicationSettings().setInternalErrorPage(InternalErrorPage.class);
    }

    /** Mounting gives pages clean, bookmarkable URLs such as /lessons/forms instead of /wicket/bookmarkable/... */
    private void mountPages() {
        mountPage("/login", LoginPage.class);
        mountPage("/register", RegisterPage.class);
        mountPage("/logout", LogoutPage.class);
        mountPage("/member", MemberDashboardPage.class);
        mountPage("/admin", AdminPage.class);
        mountPage("/access-denied", AccessDeniedPage.class);
        mountPage("/expired", PageExpiredPage.class);
        mountPage("/error/404", NotFoundPage.class);
        mountPage("/error/500", InternalErrorPage.class);
        mountPage(GREETING_PATH, GreetingPage.class);
        for (Lesson lesson : Lesson.values()) {
            mountPage(lesson.getPath(), lesson.getPageClass());
        }
    }
}
