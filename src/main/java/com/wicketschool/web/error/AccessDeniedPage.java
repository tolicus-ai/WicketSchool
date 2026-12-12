package com.wicketschool.web.error;

/**
 * Shown when a signed-in user opens a page their roles do not allow (configured with
 * {@code getApplicationSettings().setAccessDeniedPage(...)}). Anonymous users are sent to the
 * sign-in page instead.
 */
public class AccessDeniedPage extends ErrorPage {

    public AccessDeniedPage() {
        super(403, "bi-shield-x", "Access denied",
                "You are signed in, but your account does not have the role this page requires.");
    }
}
