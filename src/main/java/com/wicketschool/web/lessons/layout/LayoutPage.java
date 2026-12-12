package com.wicketschool.web.lessons.layout;

import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * Lesson 3: the tools Wicket offers to reuse markup - markup inheritance, panels, fragments,
 * borders and enclosures.
 */
public class LayoutPage extends LessonPage {

    private boolean detailedView;
    private boolean tipVisible = true;

    public LayoutPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // --- Panels: one class, three instances with different models --------------------------
        add(new InfoCardPanel("panel1", "bi-filetype-java", Model.of("Java"),
                Model.of("Behavior lives in a Java class you can test and refactor.")));
        add(new InfoCardPanel("panel2", "bi-filetype-html", Model.of("HTML"),
                Model.of("Markup lives in an HTML file next to the class.")));
        add(new InfoCardPanel("panel3", "bi-recycle", Model.of("Reuse"),
                Model.of("Use the panel as often as you like, anywhere on any page.")));

        // --- Fragments: choose inline markup at runtime ------------------------------------------
        add(newProfileFragment());
        add(new Link<Void>("toggleView") {
            @Override
            public void onClick() {
                detailedView = !detailedView;
                LayoutPage.this.replace(newProfileFragment());
            }
        }.setBody(() -> detailedView ? "Show compact view" : "Show detailed view"));

        // --- Border: wrap arbitrary content ---------------------------------------------------
        CardBorder border = new CardBorder("border", Model.of("I am a CardBorder"));
        border.add(new Label("borderContent", "This label was added to the border's body in Java."));
        add(border);

        // --- Enclosure: hide surrounding markup together with a component ----------------------
        add(new Label("tip", "Enclosures hide the surrounding markup together with their child component.") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(tipVisible);
            }
        });
        add(new Link<Void>("toggleTip") {
            @Override
            public void onClick() {
                tipVisible = !tipVisible;
            }
        }.setBody(() -> tipVisible ? "Hide the tip" : "Show the tip"));
    }

    private Fragment newProfileFragment() {
        String markupId = detailedView ? "detailedFragment" : "compactFragment";
        Fragment fragment = new Fragment("profile", markupId, this);
        fragment.add(new Label("name", "Ada Lovelace"));
        if (detailedView) {
            fragment.add(new Label("born", "10 December 1815, London"));
            fragment.add(new Label("knownFor", "The first published computer program"));
        }
        return fragment;
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{LayoutPage.class, InfoCardPanel.class, CardBorder.class};
    }
}
