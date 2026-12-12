package com.wicketschool.web.lessons.navigation;

import com.wicketschool.web.base.BasePage;
import org.apache.wicket.Page;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.request.mapper.parameter.INamedParameters.NamedPair;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import java.util.List;

/**
 * The target page of lesson 2. It can be created in two ways:
 * <ul>
 *     <li>from a URL ({@code /lessons/greeting/Ada?mood=happy}) - the bookmarkable constructor;</li>
 *     <li>from Java code with any objects - here a name and the page to return to.</li>
 * </ul>
 */
public class GreetingPage extends BasePage {

    private final String name;
    private final String mood;
    private final Page returnTo;

    /** Bookmarkable constructor: everything comes from the URL. */
    public GreetingPage(PageParameters parameters) {
        super(parameters);
        this.name = parameters.get("name").toString("stranger");
        this.mood = parameters.get("mood").toOptionalString();
        this.returnTo = null;
    }

    /** Non-bookmarkable constructor: called from Java with arbitrary objects. */
    public GreetingPage(String name, Page returnTo) {
        this.name = name;
        this.mood = null;
        this.returnTo = returnTo;
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new Label("name", name)); // escaped - try /lessons/greeting/<b>bold</b>
        add(new Label("mood", mood).setVisible(mood != null));

        PageParameters pageParameters = getPageParameters();
        List<NamedPair> named = pageParameters == null ? List.of() : pageParameters.getAllNamed();
        WebMarkupContainer parameters = new WebMarkupContainer("parameters");
        parameters.add(new ListView<>("parameter", named) {
            @Override
            protected void populateItem(ListItem<NamedPair> item) {
                item.add(new Label("key", item.getModelObject().getKey()));
                item.add(new Label("value", item.getModelObject().getValue()));
            }
        });
        parameters.setVisible(!named.isEmpty());
        add(parameters);
        add(new WebMarkupContainer("createdFromJava").setVisible(returnTo != null));

        // Returns to the very page instance that created us, with all its state.
        add(new Link<Void>("back") {
            @Override
            public void onClick() {
                setResponsePage(returnTo);
            }
        }.setVisible(returnTo != null));
        add(new BookmarkablePageLink<Void>("lesson", NavigationPage.class).setVisible(returnTo == null));
    }

    @Override
    protected String getPageTitle() {
        return "Hello, " + name;
    }
}
