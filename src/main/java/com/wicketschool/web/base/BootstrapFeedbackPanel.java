package com.wicketschool.web.base;

import org.apache.wicket.Component;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.feedback.FencedFeedbackPanel;

/**
 * A feedback panel that renders messages as Bootstrap alerts.
 * <p>
 * It extends {@link FencedFeedbackPanel}: a panel created with a <em>fence</em> component (usually a
 * form) shows the messages reported inside that fence; a panel without fence is the page-wide
 * "catch-all" that shows everything else, including session messages such as "Welcome back!".
 * This way a message is displayed exactly once, in the place it belongs.
 */
public class BootstrapFeedbackPanel extends FencedFeedbackPanel {

    /** A catch-all panel (no fence). */
    public BootstrapFeedbackPanel(String id) {
        this(id, null);
    }

    /** A panel showing the messages of {@code fence} and its children. */
    public BootstrapFeedbackPanel(String id, Component fence) {
        super(id, fence);
        setOutputMarkupId(true); // so it can be refreshed with AJAX
    }

    @Override
    protected String getCSSClass(FeedbackMessage message) {
        return "alert py-2 mb-2 " + switch (message.getLevel()) {
            case FeedbackMessage.FATAL, FeedbackMessage.ERROR -> "alert-danger";
            case FeedbackMessage.WARNING -> "alert-warning";
            case FeedbackMessage.SUCCESS -> "alert-success";
            default -> "alert-info";
        };
    }
}
