package com.wicketschool.web.base;

import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.admin.AdminPage;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.auth.LogoutPage;
import com.wicketschool.web.auth.RegisterPage;
import com.wicketschool.web.lessons.Lesson;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.Component;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.authroles.authorization.strategies.role.metadata.MetaDataRoleAuthorizationStrategy;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.image.Image;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.request.resource.PackageResourceReference;

import java.util.List;

/**
 * The Bootstrap navigation bar. It contains only stateless components (bookmarkable links), so it
 * never forces a page to be stored in the session.
 */
public class NavbarPanel extends Panel {

    public NavbarPanel(String id) {
        super(id);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        BookmarkablePageLink<Void> brand = new BookmarkablePageLink<>("brand", getApplication().getHomePage());
        brand.add(new Image("logo", new PackageResourceReference(NavbarPanel.class, "logo.svg")));
        add(brand);

        add(new ListView<>("lessons", List.of(Lesson.values())) {
            @Override
            protected void populateItem(ListItem<Lesson> item) {
                Lesson lesson = item.getModelObject();
                BookmarkablePageLink<Void> link = new BookmarkablePageLink<>("link", lesson.getPageClass());
                link.add(new Label("number", lesson.getNumber()));
                link.add(new Label("title", lesson.getTitle()));
                link.add(new WebMarkupContainer("lock").setVisible(lesson.isMembersOnly()));
                item.add(link);
            }
        });

        WebMarkupContainer memberItem = visibleWhenSignedIn(new WebMarkupContainer("memberItem"), true);
        memberItem.add(new BookmarkablePageLink<Void>("member", MemberDashboardPage.class));
        add(memberItem);

        // Authorization without annotations: only render this item for administrators.
        WebMarkupContainer adminItem = new WebMarkupContainer("adminItem");
        adminItem.add(new BookmarkablePageLink<Void>("admin", AdminPage.class));
        MetaDataRoleAuthorizationStrategy.authorize(adminItem, Component.RENDER, Roles.ADMIN);
        add(adminItem);

        WebMarkupContainer anonymous = visibleWhenSignedIn(new WebMarkupContainer("anonymous"), false);
        anonymous.add(new BookmarkablePageLink<Void>("login", LoginPage.class));
        anonymous.add(new BookmarkablePageLink<Void>("register", RegisterPage.class));
        add(anonymous);

        WebMarkupContainer signedIn = visibleWhenSignedIn(new WebMarkupContainer("signedIn"), true);
        signedIn.add(new Label("displayName", () -> SchoolSession.get().getDisplayName()));
        signedIn.add(new BookmarkablePageLink<Void>("dashboard", MemberDashboardPage.class));
        signedIn.add(new BookmarkablePageLink<Void>("logout", LogoutPage.class));
        add(signedIn);
    }

    /**
     * Visibility is decided in {@code onConfigure()}, which Wicket calls once per request before
     * rendering - the recommended place for such decisions.
     */
    private static WebMarkupContainer visibleWhenSignedIn(WebMarkupContainer container, boolean signedIn) {
        container.add(new VisibleWhenSignedInBehavior(signedIn));
        return container;
    }
}
