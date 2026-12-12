package com.wicketschool.web.base;

import org.apache.wicket.Component;
import org.apache.wicket.markup.html.panel.ComponentFeedbackPanel;

/**
 * Shows the messages of exactly one form component, styled as Bootstrap's "invalid-feedback" text
 * right below the field.
 */
public class InlineFeedbackPanel extends ComponentFeedbackPanel {

    public InlineFeedbackPanel(String id, Component filter) {
        super(id, filter);
        setOutputMarkupId(true);
    }
}
