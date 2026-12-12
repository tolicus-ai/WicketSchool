package com.wicketschool.web.lessons;

import com.wicketschool.web.HomePage;
import com.wicketschool.web.base.BasePage;
import com.wicketschool.web.base.SourceCodePanel;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import java.util.List;
import java.util.Optional;

/**
 * Base class of all lesson pages - the second level of markup inheritance:
 * {@code BasePage -> LessonPage -> e.g. FormsPage}.
 * <p>
 * It adds the lesson sidebar, the lesson header, the "source code of this page" section and the
 * previous/next links. A concrete lesson only writes its own content.
 */
public abstract class LessonPage extends BasePage {

    private final Lesson lesson;

    protected LessonPage() {
        this(new PageParameters());
    }

    protected LessonPage(PageParameters parameters) {
        super(parameters);
        this.lesson = Lesson.forPage(getClass());
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(newSidebar("sidebar"));
        add(new Label("lessonNumber", lesson.getNumber()));
        add(new WebMarkupContainer("membersOnly").setVisible(lesson.isMembersOnly()));
        add(new Label("lessonTitle", lesson.getTitle()));
        add(new Label("lessonSummary", lesson.getSummary()));
        add(new SourceCodePanel("source", getSourceClasses()));
        add(newPagerLink("previous", lesson.previous()));
        add(newPagerLink("next", lesson.next()));
    }

    public Lesson getLesson() {
        return lesson;
    }

    /** The classes whose source files are shown at the bottom of the page. */
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{getClass()};
    }

    @Override
    protected String getPageTitle() {
        return lesson.getNumber() + ". " + lesson.getTitle();
    }

    private ListView<Lesson> newSidebar(String id) {
        return new ListView<>(id, List.of(Lesson.values())) {
            @Override
            protected void populateItem(ListItem<Lesson> item) {
                Lesson entry = item.getModelObject();
                BookmarkablePageLink<Void> link = new BookmarkablePageLink<>("link", entry.getPageClass());
                if (entry == lesson) {
                    link.add(AttributeModifier.append("class", "active"));
                    link.add(AttributeModifier.replace("aria-current", "page"));
                }
                link.add(new Label("number", entry.getNumber()));
                link.add(new Label("title", entry.getTitle()));
                link.add(new WebMarkupContainer("lock").setVisible(entry.isMembersOnly()));
                item.add(link);
            }
        };
    }

    private static BookmarkablePageLink<Void> newPagerLink(String id, Optional<Lesson> target) {
        BookmarkablePageLink<Void> link = target.isPresent()
                ? new BookmarkablePageLink<>(id, target.get().getPageClass())
                : new BookmarkablePageLink<>(id, HomePage.class);
        link.add(new Label("title", target.map(Lesson::getTitle).orElse("")));
        link.setVisible(target.isPresent());
        return link;
    }
}
