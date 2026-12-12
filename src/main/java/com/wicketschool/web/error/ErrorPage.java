package com.wicketschool.web.error;

import com.wicketschool.web.base.BasePage;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.request.http.WebResponse;

/**
 * Base class of the error pages. Subclasses only pass texts and the HTTP status code; they have no
 * markup of their own and reuse {@code ErrorPage.html} (Wicket looks up the markup of the superclass
 * when a class has none).
 */
public abstract class ErrorPage extends BasePage {

    private final int statusCode;
    private final String icon;
    private final String title;
    private final String message;

    protected ErrorPage(int statusCode, String icon, String title, String message) {
        this.statusCode = statusCode;
        this.icon = icon;
        this.title = title;
        this.message = message;
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new WebMarkupContainer("icon").add(AttributeModifier.append("class", icon)));
        add(new Label("status", statusCode));
        add(new Label("title", title));
        add(new Label("message", message));
        add(new BookmarkablePageLink<Void>("home", getApplication().getHomePage()));
    }

    /** Sends the right HTTP status code, so browsers, crawlers and monitoring see the error. */
    @Override
    protected void configureResponse(WebResponse response) {
        super.configureResponse(response);
        response.setStatus(statusCode);
    }

    @Override
    public boolean isErrorPage() {
        return true;
    }

    @Override
    public boolean isVersioned() {
        return false;
    }

    @Override
    protected String getPageTitle() {
        return title;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
