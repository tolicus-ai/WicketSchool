package com.wicketschool.web.lessons.authorization;

import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.admin.AdminPage;
import com.wicketschool.web.lessons.LessonPage;
import com.wicketschool.web.lessons.upload.FileUploadPage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.Component;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.authroles.authorization.strategies.role.metadata.MetaDataRoleAuthorizationStrategy;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * Lesson 8: authorization at three levels - whole pages (annotations), single components
 * (annotations and the metadata strategy) and programmatic checks in {@code onConfigure()}.
 */
public class AuthorizationLessonPage extends LessonPage {

    public AuthorizationLessonPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // --- What the current user may do -------------------------------------------------------
        add(new Label("status", () -> SchoolSession.get().isSignedIn()
                ? "signed in as " + SchoolSession.get().getUsername()
                : "anonymous"));
        add(new Label("hasUser", () -> yesNo(SchoolSession.get().hasRole(Roles.USER))));
        add(new Label("hasAdmin", () -> yesNo(SchoolSession.get().hasRole(Roles.ADMIN))));
        add(new Label("memberOutcome", () -> outcome(Roles.USER)));
        add(new Label("adminOutcome", () -> outcome(Roles.ADMIN)));

        // --- Page level: links to protected pages ----------------------------------------------
        add(new BookmarkablePageLink<Void>("memberPage", MemberDashboardPage.class));
        add(new BookmarkablePageLink<Void>("filesPage", FileUploadPage.class));
        add(new BookmarkablePageLink<Void>("adminPage", AdminPage.class));

        // --- Component level with an annotation --------------------------------------------------
        add(new AdminOnlyPanel("adminOnly"));

        // --- Component level with the metadata strategy: only members may click -------------------
        Link<Void> membersButton = new Link<>("membersButton") {
            @Override
            public void onClick() {
                success(getString("membersButton.clicked"));
            }
        };
        MetaDataRoleAuthorizationStrategy.authorize(membersButton, Component.ENABLE, Roles.USER);
        add(membersButton);

        // --- Programmatic check -------------------------------------------------------------------
        add(new Label("adminHint", "As an administrator you can manage users on the admin page.") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(SchoolSession.get().hasRole(Roles.ADMIN));
            }
        });
    }

    private static String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    /** Predicts what happens when the current user opens a page requiring the given role. */
    private static String outcome(String requiredRole) {
        SchoolSession session = SchoolSession.get();
        if (!session.isSignedIn()) {
            return "redirect to the sign-in page";
        }
        return session.hasRole(requiredRole) ? "the page is shown" : "Access denied page (HTTP 403)";
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{AuthorizationLessonPage.class, AdminOnlyPanel.class};
    }
}
