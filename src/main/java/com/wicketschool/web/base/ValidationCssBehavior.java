package com.wicketschool.web.base;

import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;

/**
 * Adds Bootstrap's {@code is-invalid} CSS class to a form component whose last validation failed,
 * which paints the field red.
 * <p>
 * {@link #addTo(Form)} attaches the behavior to every form component of a form in one call.
 */
public class ValidationCssBehavior extends Behavior {

    public static <T extends Form<?>> T addTo(T form) {
        form.visitFormComponents((formComponent, visit) -> formComponent.add(new ValidationCssBehavior()));
        return form;
    }

    @Override
    public void onComponentTag(Component component, ComponentTag tag) {
        super.onComponentTag(component, tag);
        if (component instanceof FormComponent<?> formComponent && !formComponent.isValid()) {
            tag.append("class", "is-invalid", " ");
        }
    }
}
