package com.wicketschool.web.base;

import com.wicketschool.web.SchoolSession;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;

/**
 * Shows its component only to signed-in visitors (or only to anonymous ones).
 * <p>
 * A {@link Behavior} lets us reuse this rule on any component without subclassing it.
 */
public class VisibleWhenSignedInBehavior extends Behavior {

    private final boolean visibleWhenSignedIn;

    public VisibleWhenSignedInBehavior(boolean visibleWhenSignedIn) {
        this.visibleWhenSignedIn = visibleWhenSignedIn;
    }

    @Override
    public void onConfigure(Component component) {
        super.onConfigure(component);
        component.setVisible(SchoolSession.get().isSignedIn() == visibleWhenSignedIn);
    }
}
