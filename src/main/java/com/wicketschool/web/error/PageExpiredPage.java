package com.wicketschool.web.error;

/**
 * Shown when a stateful page can no longer be found, typically because the session timed out
 * and the user then clicked a link or submitted a form on an old page.
 */
public class PageExpiredPage extends ErrorPage {

    public PageExpiredPage() {
        super(410, "bi-hourglass-bottom", "Page expired",
                "This page is no longer available, most likely because your session timed out. Please start again.");
    }
}
