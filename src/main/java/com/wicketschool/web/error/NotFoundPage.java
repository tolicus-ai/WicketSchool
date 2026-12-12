package com.wicketschool.web.error;

/**
 * Rendered for unknown URLs: the servlet container forwards its 404 errors to {@code /error/404}
 * (see the {@code <error-page>} entry in web.xml), where this page is mounted.
 */
public class NotFoundPage extends ErrorPage {

    public NotFoundPage() {
        super(404, "bi-signpost-2", "Page not found",
                "The page you are looking for does not exist. Maybe the link is outdated?");
    }
}
