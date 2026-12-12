package com.wicketschool.web.lessons.ajax;

import com.wicketschool.domain.GlossaryEntry;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.GenericPanel;
import org.apache.wicket.model.IModel;

/**
 * The content of the modal dialog: details of one glossary entry. The panel does not know the
 * dialog it is shown in - whoever opens it decides what "close" means by implementing
 * {@link #onClose(AjaxRequestTarget)}.
 */
public abstract class GlossaryDetailPanel extends GenericPanel<GlossaryEntry> {

    protected GlossaryDetailPanel(String id, IModel<GlossaryEntry> entry) {
        super(id, entry);
        add(new Label("name", entry.map(GlossaryEntry::getName)));
        add(new Label("category", entry.map(e -> e.getCategory().getLabel())));
        add(new Label("className", entry.map(GlossaryEntry::getClassName)));
        add(new Label("description", entry.map(GlossaryEntry::getDescription)));
        add(newCloseLink("closeX"));
        add(newCloseLink("close"));
    }

    protected abstract void onClose(AjaxRequestTarget target);

    private AjaxLink<Void> newCloseLink(String id) {
        return new AjaxLink<>(id) {
            @Override
            public void onClick(AjaxRequestTarget target) {
                onClose(target);
            }
        };
    }
}
