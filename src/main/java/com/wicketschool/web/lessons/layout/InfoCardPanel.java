package com.wicketschool.web.lessons.layout;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;

/**
 * A reusable panel: an icon, a title and a text. Its markup lives in {@code InfoCardPanel.html},
 * between {@code <wicket:panel>} tags. Use it anywhere with {@code add(new InfoCardPanel(...))}.
 */
public class InfoCardPanel extends Panel {

    public InfoCardPanel(String id, String icon, IModel<String> title, IModel<String> text) {
        super(id);
        add(new WebMarkupContainer("icon").add(AttributeModifier.append("class", icon)));
        add(new Label("title", title));
        add(new Label("text", text));
    }
}
