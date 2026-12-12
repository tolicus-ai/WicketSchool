package com.wicketschool.web.lessons.persistence;

import com.wicketschool.config.AppConfig;
import com.wicketschool.config.PersistenceConfig;
import com.wicketschool.domain.User;
import com.wicketschool.service.SiteStatistics;
import com.wicketschool.service.StatisticsService;
import com.wicketschool.service.UserService;
import com.wicketschool.web.base.EntityModel;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.lang.Bytes;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Lesson 10: how Wicket pages reach the database - Spring beans injected with {@code @SpringBean},
 * transactional services, JPA entities, and detachable models that keep entities out of the session.
 */
public class PersistenceLessonPage extends LessonPage {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    @SpringBean
    private StatisticsService statisticsService;

    @SpringBean
    private UserService userService;

    /** Incremented by the detachable model's load() - shows how often the database is queried. */
    private int loadCount;
    private String lastLoadedAt = "-";

    public PersistenceLessonPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // --- @SpringBean in action ----------------------------------------------------------------
        IModel<SiteStatistics> stats = LoadableDetachableModel.of(statisticsService::current);
        add(new Label("users", stats.map(SiteStatistics::users)));
        add(new Label("files", stats.map(SiteStatistics::uploadedFiles)));
        add(new Label("bytes", stats.map(s -> Bytes.bytes(s.uploadedBytes()).toString())));
        add(new Label("messages", stats.map(SiteStatistics::contactMessages)));
        add(new Label("glossary", stats.map(SiteStatistics::glossaryEntries)));
        add(new Label("proxyClass", () -> statisticsService.getClass().getName()));

        // --- A LoadableDetachableModel: loaded once per request, never serialized ---------------
        IModel<List<User>> newestUsers = new LoadableDetachableModel<>() {
            @Override
            protected List<User> load() {
                loadCount++;
                lastLoadedAt = LocalTime.now().truncatedTo(ChronoUnit.MILLIS).format(TIME);
                return userService.findNewest(5);
            }
        };
        add(new ListView<>("newestUsers", newestUsers) {
            @Override
            protected void populateItem(ListItem<User> item) {
                item.add(new Label("displayName", item.getModel().map(User::getDisplayName)));
                item.add(new Label("username", item.getModel().map(User::getUsername)));
            }
        });
        add(new Label("loadCount", () -> loadCount));
        add(new Label("lastLoadedAt", () -> lastLoadedAt));
        add(new Link<Void>("rerender") {
            @Override
            public void onClick() {
                // nothing to do: the click just causes a new request that renders the page again
            }
        });
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{PersistenceLessonPage.class, AppConfig.class, PersistenceConfig.class,
                EntityModel.class};
    }
}
