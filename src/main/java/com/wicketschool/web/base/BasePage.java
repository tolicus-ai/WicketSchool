package com.wicketschool.web.base;

import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import java.time.Year;

/**
 * The layout shared by every page of the site: HTML head, navigation bar, feedback area, footer.
 * <p>
 * <b>Markup inheritance</b>: {@code BasePage.html} contains a {@code <wicket:child/>} tag. A subclass
 * page provides its own markup between {@code <wicket:extend>} tags, and Wicket merges the two.
 * Subclasses therefore only write the content that is specific to them.
 */
public abstract class BasePage extends WebPage {

    protected BasePage() {
        super();
    }

    protected BasePage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new Label("pageTitle", () -> getPageTitle() + " · Wicket School"));
        add(new NavbarPanel("navbar"));
        // catch-all feedback panel: shows session messages ("Welcome back!") and page messages
        add(new BootstrapFeedbackPanel("feedback"));
        add(new Label("wicketVersion", getApplication().getFrameworkSettings().getVersion()));
        add(new Label("year", Year.now().toString()));
    }

    /** Text for the browser tab. Override in subclasses. */
    protected String getPageTitle() {
        return "Learn Apache Wicket";
    }

    @Override
    public void renderHead(IHeaderResponse response) {
        super.renderHead(response);
        response.render(FrontendResources.bootstrapCss());
        response.render(FrontendResources.bootstrapIconsCss());
        response.render(FrontendResources.schoolCss());
        response.render(FrontendResources.bootstrapJs());
    }
}
