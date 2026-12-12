package com.wicketschool.web.lessons.authorization;

import org.apache.wicket.authorization.Action;
import org.apache.wicket.authroles.authorization.strategies.role.Roles;
import org.apache.wicket.authroles.authorization.strategies.role.annotations.AuthorizeAction;
import org.apache.wicket.markup.html.panel.Panel;

/**
 * A panel that only administrators get to see. The annotation is evaluated by the
 * {@code AnnotationsRoleAuthorizationStrategy} every time the panel is about to be rendered.
 */
@AuthorizeAction(action = Action.RENDER, roles = Roles.ADMIN)
public class AdminOnlyPanel extends Panel {

    public AdminOnlyPanel(String id) {
        super(id);
    }
}
