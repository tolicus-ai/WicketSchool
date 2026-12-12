package com.wicketschool.web.lessons.authentication;

import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.auth.LogoutPage;
import com.wicketschool.web.auth.RegisterPage;
import com.wicketschool.web.base.VisibleWhenSignedInBehavior;
import com.wicketschool.web.lessons.LessonPage;
import com.wicketschool.web.lessons.upload.FileUploadPage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * Lesson 7: how sign-in, sign-out and registration work with wicket-auth-roles. The live part shows
 * the state of the current session; the real work happens in {@link SchoolSession},
 * {@link LoginPage}, {@link RegisterPage} and {@link LogoutPage}.
 */
public class AuthenticationLessonPage extends LessonPage {

    public AuthenticationLessonPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        WebMarkupContainer anonymous = new WebMarkupContainer("anonymous");
        anonymous.add(new VisibleWhenSignedInBehavior(false));
        anonymous.add(new BookmarkablePageLink<Void>("login", LoginPage.class));
        anonymous.add(new BookmarkablePageLink<Void>("register", RegisterPage.class));
        add(anonymous);

        WebMarkupContainer signedIn = new WebMarkupContainer("signedIn");
        signedIn.add(new VisibleWhenSignedInBehavior(true));
        signedIn.add(new Label("displayName", () -> SchoolSession.get().getDisplayName()));
        signedIn.add(new Label("username", () -> SchoolSession.get().getUsername()));
        signedIn.add(new Label("roles", () -> String.join(", ", SchoolSession.get().getRoles())));
        signedIn.add(new BookmarkablePageLink<Void>("dashboard", MemberDashboardPage.class));
        signedIn.add(new BookmarkablePageLink<Void>("logout", LogoutPage.class));
        add(signedIn);

        add(new BookmarkablePageLink<Void>("filesLesson", FileUploadPage.class));
        add(new Label("sessionClass", () -> getSession().getClass().getSimpleName()));
        add(new Label("temporary", () -> getSession().isTemporary() ? "yes (no HTTP session yet)" : "no"));
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{AuthenticationLessonPage.class, SchoolSession.class, LoginPage.class,
                RegisterPage.class, LogoutPage.class};
    }
}
