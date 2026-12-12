package com.wicketschool.web;

import com.wicketschool.service.DemoDataInitializer;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.base.BasePage;
import com.wicketschool.web.base.SourceCodePanel;
import com.wicketschool.web.base.VisibleWhenSignedInBehavior;
import com.wicketschool.web.lessons.Lesson;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import java.util.List;

/**
 * The start page: what Wicket is, the list of lessons and how this site is built.
 * <p>
 * Like every page that should be reachable through a URL, it is <em>bookmarkable</em>: it has a
 * public constructor that is either empty or takes {@link PageParameters}.
 */
public class HomePage extends BasePage {

    public HomePage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        add(new BookmarkablePageLink<Void>("start", Lesson.COMPONENTS.getPageClass()));
        add(new BookmarkablePageLink<Void>("signIn", LoginPage.class)
                .add(new VisibleWhenSignedInBehavior(false)));

        add(new ListView<>("lessons", List.of(Lesson.values())) {
            @Override
            protected void populateItem(ListItem<Lesson> item) {
                Lesson lesson = item.getModelObject();
                BookmarkablePageLink<Void> link = new BookmarkablePageLink<>("link", lesson.getPageClass());
                link.add(new WebMarkupContainer("icon").add(AttributeModifier.append("class", lesson.getIcon())));
                link.add(new Label("number", "Lesson " + lesson.getNumber()));
                link.add(new WebMarkupContainer("lock").setVisible(lesson.isMembersOnly()));
                link.add(new Label("title", lesson.getTitle()));
                link.add(new Label("summary", lesson.getSummary()));
                item.add(link);
            }
        });

        add(new ListView<>("stack", TechnologyStack.entries()) {
            @Override
            protected void populateItem(ListItem<TechnologyStack.Entry> item) {
                TechnologyStack.Entry entry = item.getModelObject();
                item.add(new Label("name", entry.name()));
                item.add(new Label("version", entry.version()));
                item.add(new Label("purpose", entry.purpose()));
            }
        });

        add(new Label("adminUser", DemoDataInitializer.ADMIN_USERNAME));
        add(new Label("adminPassword", DemoDataInitializer.ADMIN_PASSWORD));
        add(new Label("studentUser", DemoDataInitializer.STUDENT_USERNAME));
        add(new Label("studentPassword", DemoDataInitializer.STUDENT_PASSWORD));

        add(new SourceCodePanel("source", HomePage.class, TechnologyStack.class));
    }

    @Override
    protected String getPageTitle() {
        return "Learn Apache Wicket by example";
    }
}
