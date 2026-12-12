package com.wicketschool.web.admin;

import com.wicketschool.domain.ContactMessage;
import com.wicketschool.domain.User;
import com.wicketschool.service.ContactService;
import com.wicketschool.service.SiteStatistics;
import com.wicketschool.service.StatisticsService;
import com.wicketschool.service.UserService;
import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.base.BasePage;
import com.wicketschool.web.base.BootstrapDataTable;
import com.wicketschool.web.base.SourceCodePanel;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.authroles.authorization.strategies.role.annotations.AuthorizeInstantiation;
import org.apache.wicket.extensions.markup.html.repeater.data.grid.ICellPopulator;
import org.apache.wicket.extensions.markup.html.repeater.data.table.AbstractColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.DataTable;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.PropertyColumn;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.markup.repeater.Item;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.util.lang.Bytes;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Administration: site statistics, user management and the contact messages.
 * Only users with the ADMIN role may instantiate this page.
 */
@AuthorizeInstantiation(Roles.ADMIN)
public class AdminPage extends BasePage {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @SpringBean
    private UserService userService;

    @SpringBean
    private ContactService contactService;

    @SpringBean
    private StatisticsService statisticsService;

    private WebMarkupContainer statistics;
    private DataTable<User, String> userTable;

    public AdminPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(statistics = newStatistics("statistics"));
        add(userTable = newUserTable("users"));
        add(newMessages("messages"));
        add(new SourceCodePanel("source", AdminPage.class, UserDataProvider.class));
    }

    private WebMarkupContainer newStatistics(String id) {
        IModel<SiteStatistics> stats = LoadableDetachableModel.of(statisticsService::current);
        WebMarkupContainer container = new WebMarkupContainer(id);
        container.setOutputMarkupId(true);
        container.add(new Label("userCount", stats.map(SiteStatistics::users)));
        container.add(new Label("fileCount", stats.map(SiteStatistics::uploadedFiles)));
        container.add(new Label("fileBytes", stats.map(s -> Bytes.bytes(s.uploadedBytes()).toString())));
        container.add(new Label("messageCount", stats.map(SiteStatistics::contactMessages)));
        container.add(new Label("glossaryCount", stats.map(SiteStatistics::glossaryEntries)));
        return container;
    }

    private DataTable<User, String> newUserTable(String id) {
        List<IColumn<User, String>> columns = List.of(
                new PropertyColumn<>(Model.of("Username"), "username", "username"),
                new PropertyColumn<>(Model.of("Display name"), "displayName", "displayName"),
                new PropertyColumn<>(Model.of("E-mail"), "email", "email"),
                new LambdaColumn<>(Model.of("Roles"), user -> String.join(", ", user.getRoleNames())),
                new LambdaColumn<>(Model.of("Registered"), "createdAt", user -> DATE_TIME.format(user.getCreatedAt())),
                new AbstractColumn<User, String>(Model.of("Administrator")) {
                    @Override
                    public void populateItem(Item<ICellPopulator<User>> cell, String componentId, IModel<User> row) {
                        cell.add(new AdminToggle(componentId, row));
                    }
                });
        BootstrapDataTable<User, String> table = new BootstrapDataTable<>(id, columns, new UserDataProvider(), 10);
        table.setOutputMarkupId(true);
        return table;
    }

    private WebMarkupContainer newMessages(String id) {
        WebMarkupContainer container = new WebMarkupContainer(id);
        container.setOutputMarkupId(true);
        IModel<List<ContactMessage>> messages = LoadableDetachableModel.of(contactService::findNewestFirst);

        container.add(new ListView<>("message", messages) {
            @Override
            protected void populateItem(ListItem<ContactMessage> item) {
                ContactMessage message = item.getModelObject();
                Long messageId = message.getId(); // capture the id, not the entity
                item.add(new Label("name", message.getName()));
                item.add(new Label("email", message.getEmail()));
                item.add(new Label("topic", getString("ContactTopic." + message.getTopic().name())));
                item.add(new Label("createdAt", DATE_TIME.format(message.getCreatedAt())));
                item.add(new Label("text", message.getMessage()));
                item.add(new AjaxLink<Void>("delete") {
                    @Override
                    public void onClick(AjaxRequestTarget target) {
                        contactService.delete(messageId);
                        target.add(container, statistics);
                    }
                });
            }
        });
        container.add(new WebMarkupContainer("empty") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(messages.getObject().isEmpty());
            }
        });
        return container;
    }

    @Override
    protected String getPageTitle() {
        return "Administration";
    }

    /**
     * The "Administrator" cell: a button that grants or revokes the ADMIN role. Its markup is a
     * {@code <wicket:fragment>} inside {@code AdminPage.html}.
     */
    private final class AdminToggle extends Fragment {

        AdminToggle(String id, IModel<User> user) {
            super(id, "adminToggleFragment", AdminPage.this, user);
            AjaxLink<User> toggle = new AjaxLink<>("toggle", user) {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    User row = getModelObject();
                    userService.setAdmin(row.getId(), !row.isAdmin());
                    target.add(userTable, statistics);
                }

                @Override
                protected void onConfigure() {
                    super.onConfigure();
                    // Admins cannot remove their own admin role - they would lock themselves out.
                    setEnabled(!Objects.equals(getModelObject().getId(), SchoolSession.get().requireUserId()));
                }
            };
            toggle.add(AttributeModifier.append("class",
                    user.map(u -> u.isAdmin() ? "btn-outline-danger" : "btn-outline-success")));
            toggle.add(new Label("label", user.map(u -> u.isAdmin() ? "Revoke admin" : "Make admin")));
            add(toggle);
        }
    }
}
