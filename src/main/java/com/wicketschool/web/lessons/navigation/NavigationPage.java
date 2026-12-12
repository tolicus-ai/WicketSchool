package com.wicketschool.web.lessons.navigation;

import com.wicketschool.web.HomePage;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.RequiredTextField;
import org.apache.wicket.markup.html.form.StatelessForm;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.model.LambdaModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.validation.validator.StringValidator;

/**
 * Lesson 2: bookmarkable pages, page parameters, mounted URLs, navigation from Java code and
 * passing objects between stateful page instances.
 */
public class NavigationPage extends LessonPage {

    private String name;
    private int visitsToGreeting;

    public NavigationPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // --- 1. Bookmarkable links ------------------------------------------------------------
        add(new BookmarkablePageLink<Void>("homeLink", HomePage.class));
        PageParameters ada = new PageParameters().set("name", "Ada");
        add(new BookmarkablePageLink<Void>("greetAda", GreetingPage.class, ada));
        PageParameters linus = new PageParameters().set("name", "Linus").set("mood", "curious");
        add(new BookmarkablePageLink<Void>("greetLinus", GreetingPage.class, linus));
        // mapUrlFor() shows the URL Wicket generates for a page class and its parameters
        add(new Label("adaUrl", () -> "/" + getRequestCycle().mapUrlFor(GreetingPage.class, ada)));
        add(new Label("linusUrl", () -> "/" + getRequestCycle().mapUrlFor(GreetingPage.class, linus)));

        // --- 2. Navigating from Java: a stateless form that redirects --------------------------
        StatelessForm<Void> form = new StatelessForm<>("greetForm") {
            @Override
            protected void onSubmit() {
                setResponsePage(GreetingPage.class, new PageParameters().set("name", name));
            }
        };
        form.add(new RequiredTextField<>("name", LambdaModel.of(() -> name, value -> name = value))
                .add(StringValidator.maximumLength(40)));
        form.add(new BootstrapFeedbackPanel("feedback", form));
        add(ValidationCssBehavior.addTo(form));

        // --- 3. Passing objects to a page instance (stateful navigation) -------------------------
        add(new Label("visits", () -> visitsToGreeting));
        add(new Link<Void>("openWithObject") {
            @Override
            public void onClick() {
                visitsToGreeting++;
                // a page is just a Java object: create it with any constructor and pass objects
                setResponsePage(new GreetingPage("Visitor #" + visitsToGreeting, NavigationPage.this));
            }
        });
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{NavigationPage.class, GreetingPage.class};
    }
}
