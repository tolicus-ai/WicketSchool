package com.wicketschool.web.lessons.layout;

import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.border.Border;
import org.apache.wicket.model.IModel;

/**
 * A border wraps whatever you put inside it with its own markup. {@code CardBorder.html}
 * defines the card around a {@code <wicket:body/>} tag, where the wrapped content goes.
 * <p>
 * Components of the wrapped content are added with {@link #add} as usual (Wicket places them in the
 * body); components of the border itself are added with {@link #addToBorder}.
 */
public class CardBorder extends Border {

    public CardBorder(String id, IModel<String> title) {
        super(id);
        addToBorder(new Label("title", title));
    }
}
