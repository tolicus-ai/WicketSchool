package com.wicketschool.web.auth;

import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.base.BasePage;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * Signs the user out and confirms it.
 * <p>
 * {@code invalidate()} signs out immediately and destroys the HTTP session at the end of the request.
 * The page itself is stateless, so rendering it does not create a new session.
 */
public class LogoutPage extends BasePage {

    public LogoutPage(PageParameters parameters) {
        super(parameters);
        SchoolSession.get().invalidate();
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new BookmarkablePageLink<Void>("home", getApplication().getHomePage()));
        add(new BookmarkablePageLink<Void>("login", LoginPage.class));
    }

    @Override
    public boolean isVersioned() {
        return false;
    }

    @Override
    protected String getPageTitle() {
        return "Signed out";
    }
}
