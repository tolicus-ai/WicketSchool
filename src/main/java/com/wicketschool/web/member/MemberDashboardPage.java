package com.wicketschool.web.member;

import com.wicketschool.domain.User;
import com.wicketschool.service.FileStorageService;
import com.wicketschool.service.UserService;
import com.wicketschool.web.SchoolSession;
import com.wicketschool.web.admin.AdminPage;
import com.wicketschool.web.base.BasePage;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.EntityModel;
import com.wicketschool.web.base.SourceCodePanel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.lessons.upload.FileUploadPage;
import org.apache.wicket.Component;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.authroles.authorization.strategies.role.annotations.AuthorizeInstantiation;
import org.apache.wicket.authroles.authorization.strategies.role.metadata.MetaDataRoleAuthorizationStrategy;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Button;
import org.apache.wicket.markup.html.form.EmailTextField;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.PasswordTextField;
import org.apache.wicket.markup.html.form.RequiredTextField;
import org.apache.wicket.markup.html.form.validation.EqualPasswordInputValidator;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.validation.validator.StringValidator;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * The private home of a signed-in member.
 * <p>
 * {@code @AuthorizeInstantiation(Roles.USER)} is all it takes to protect it: Wicket refuses to
 * create the page for anonymous visitors and sends them to the sign-in page first.
 */
@AuthorizeInstantiation(Roles.USER)
public class MemberDashboardPage extends BasePage {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy");

    @SpringBean
    private UserService userService;

    @SpringBean
    private FileStorageService fileStorageService;

    public MemberDashboardPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        Long userId = SchoolSession.get().requireUserId();
        // Only the id is stored with the page; the user is reloaded once per request.
        IModel<User> user = new EntityModel<>(userId, userService::getById);

        addAccountCard(user, userId);
        add(newProfileForm(user, userId));
        add(newPasswordForm(userId));
        add(new SourceCodePanel("source", MemberDashboardPage.class));
    }

    private void addAccountCard(IModel<User> user, Long userId) {
        add(new Label("welcomeName", user.map(User::getDisplayName)));
        add(new Label("username", user.map(User::getUsername)));
        add(new Label("email", user.map(User::getEmail)));
        add(new Label("memberSince", user.map(u -> DATE.format(u.getCreatedAt()))));
        add(new ListView<>("roles", user.map(u -> List.copyOf(u.getRoleNames()))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("role", item.getModel()));
            }
        });
        add(new Label("fileCount", () -> fileStorageService.findByOwner(userId).size()));
        add(new BookmarkablePageLink<Void>("filesLink", FileUploadPage.class));

        BookmarkablePageLink<Void> adminLink = new BookmarkablePageLink<>("adminLink", AdminPage.class);
        MetaDataRoleAuthorizationStrategy.authorize(adminLink, Component.RENDER, Roles.ADMIN);
        add(adminLink);
    }

    private Form<ProfileData> newProfileForm(IModel<User> user, Long userId) {
        ProfileData profile = new ProfileData(user.getObject().getDisplayName(), user.getObject().getEmail());
        Form<ProfileData> form = new Form<>("profileForm", new CompoundPropertyModel<>(profile)) {
            @Override
            protected void onSubmit() {
                ProfileData data = getModelObject();
                userService.updateProfile(userId, data.getDisplayName(), data.getEmail());
                SchoolSession.get().refresh(); // the navigation bar shows the new name immediately
                success(getString("profile.saved"));
            }
        };
        form.add(new RequiredTextField<String>("displayName").add(StringValidator.maximumLength(80)));
        form.add(new EmailTextField("email").setRequired(true).add(StringValidator.maximumLength(120)));
        form.add(new BootstrapFeedbackPanel("feedback", form));
        return ValidationCssBehavior.addTo(form);
    }

    private Form<PasswordData> newPasswordForm(Long userId) {
        Form<PasswordData> form = new Form<>("passwordForm", new CompoundPropertyModel<>(new PasswordData()));
        PasswordTextField currentPassword = new PasswordTextField("currentPassword");
        PasswordTextField newPassword = new PasswordTextField("newPassword");
        newPassword.add(StringValidator.minimumLength(8));
        PasswordTextField confirmPassword = new PasswordTextField("confirmPassword");
        form.add(currentPassword, newPassword, confirmPassword);
        form.add(new EqualPasswordInputValidator(newPassword, confirmPassword));
        form.add(new BootstrapFeedbackPanel("feedback", form));

        form.add(new Button("change") {
            @Override
            public void onSubmit() {
                PasswordData data = form.getModelObject();
                boolean changed = userService.changePassword(userId, data.getCurrentPassword(), data.getNewPassword());
                data.clear();
                if (changed) {
                    form.success(getString("password.changed"));
                } else {
                    currentPassword.error(getString("password.wrong"));
                }
            }
        });
        return ValidationCssBehavior.addTo(form);
    }

    @Override
    protected String getPageTitle() {
        return "My dashboard";
    }

    /** Form bean of the profile form. */
    public static class ProfileData implements Serializable {
        private String displayName;
        private String email;

        public ProfileData(String displayName, String email) {
            this.displayName = displayName;
            this.email = email;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    /** Form bean of the change-password form. */
    public static class PasswordData implements Serializable {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;

        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }

        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }

        void clear() {
            currentPassword = null;
            newPassword = null;
            confirmPassword = null;
        }
    }
}
