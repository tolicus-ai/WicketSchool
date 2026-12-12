package com.wicketschool.web;

import com.wicketschool.domain.User;
import com.wicketschool.service.UserService;
import org.apache.wicket.Session;
import org.apache.wicket.authroles.authentication.AuthenticatedWebSession;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.injection.Injector;
import org.apache.wicket.request.Request;
import org.apache.wicket.spring.injection.annot.SpringBean;

import java.util.Optional;
import java.util.Set;

/**
 * The Wicket session of one visitor.
 * <p>
 * {@link AuthenticatedWebSession} implements the sign-in bookkeeping; we only have to say how
 * credentials are checked ({@link #authenticate}) and which roles the user has ({@link #getRoles}).
 * <p>
 * The session is serialized together with the HTTP session, so it stores only small, serializable
 * values (id, names, role names) - never the {@link User} entity itself.
 */
public class SchoolSession extends AuthenticatedWebSession {

    @SpringBean
    private UserService userService;

    private Long userId;
    private String username;
    private String displayName;
    private Set<String> roleNames = Set.of();

    public SchoolSession(Request request) {
        super(request);
        // A session is not a component, so @SpringBean fields are not injected automatically.
        Injector.get().inject(this);
    }

    public static SchoolSession get() {
        return (SchoolSession) Session.get();
    }

    /** Called by {@link #signIn(String, String)}. */
    @Override
    protected boolean authenticate(String username, String password) {
        Optional<User> user = userService.authenticate(username, password);
        user.ifPresent(this::remember);
        return user.isPresent();
    }

    @Override
    public Roles getRoles() {
        return isSignedIn() ? new Roles(roleNames.toArray(String[]::new)) : new Roles();
    }

    @Override
    public void signOut() {
        super.signOut();
        userId = null;
        username = null;
        displayName = null;
        roleNames = Set.of();
        dirty();
    }

    /** Re-reads the signed-in user from the database, e.g. after the profile was edited. */
    public void refresh() {
        if (userId != null) {
            userService.findById(userId).ifPresentOrElse(this::remember, this::signOut);
        }
    }

    public Optional<Long> getUserId() {
        return Optional.ofNullable(userId);
    }

    /** The id of the signed-in user; only call this on pages that require authentication. */
    public Long requireUserId() {
        return getUserId().orElseThrow(() -> new IllegalStateException("Nobody is signed in"));
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean hasRole(String role) {
        return getRoles().hasRole(role);
    }

    private void remember(User user) {
        this.userId = user.getId();
        this.username = user.getUsername();
        this.displayName = user.getDisplayName();
        this.roleNames = Set.copyOf(user.getRoleNames());
        dirty(); // tell the session store that this session changed
    }
}
