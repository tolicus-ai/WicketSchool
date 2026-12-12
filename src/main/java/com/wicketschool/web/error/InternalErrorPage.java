package com.wicketschool.web.error;

/**
 * Shown for unexpected exceptions in DEPLOYMENT mode. It deliberately reveals no details: stack
 * traces belong in the server log, not in the browser.
 */
public class InternalErrorPage extends ErrorPage {

    public InternalErrorPage() {
        super(500, "bi-bug", "Something went wrong",
                "An unexpected error occurred. It has been logged - please try again later.");
    }
}
