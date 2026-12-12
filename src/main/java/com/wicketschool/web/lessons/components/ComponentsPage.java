package com.wicketschool.web.lessons.components;

import com.wicketschool.web.base.NavbarPanel;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.image.Image;
import org.apache.wicket.markup.html.link.ExternalLink;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.PropertyModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.request.resource.PackageResourceReference;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Lesson 1: components, the component tree, models, links and the most important rule of all -
 * the hierarchy in Java must match the hierarchy in the HTML.
 */
public class ComponentsPage extends LessonPage {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** Plain fields of a page are its state: they survive between requests. */
    private int clicks;
    private final Person person = Person.sample();

    public ComponentsPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // --- 1. The simplest component: a Label with a fixed text --------------------------
        add(new Label("greeting", "Hello, Wicket!"));

        // --- 2. Models ----------------------------------------------------------------------
        add(new Label("staticModel", Model.of("I am a String stored in a Model.")));
        // IModel is a functional interface: a lambda is a model that is evaluated at render time
        add(new Label("lambdaModel", () -> LocalTime.now().format(TIME)));
        // a method reference works just as well and is type-safe
        add(new Label("methodReference", person::getName));
        // PropertyModel uses a property expression - flexible, but not checked by the compiler
        add(new Label("propertyModel", PropertyModel.of(person, "city")));

        // CompoundPropertyModel: children without a model use their wicket:id as property name
        WebMarkupContainer personCard = new WebMarkupContainer("personCard", new CompoundPropertyModel<>(person));
        personCard.add(new Label("name"));
        personCard.add(new Label("email"));
        personCard.add(new Label("city"));
        add(personCard);

        // --- 3. Links and state ------------------------------------------------------------
        add(new Label("clicks", () -> clicks));
        add(new Link<Void>("increment") {
            @Override
            public void onClick() {
                clicks++;
            }
        });
        add(new Link<Void>("reset") {
            @Override
            public void onClick() {
                clicks = 0;
            }

            @Override
            protected void onConfigure() {
                super.onConfigure();
                setEnabled(clicks > 0);
            }
        });
        add(new WebMarkupContainer("bonus") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(clicks >= 3);
            }
        });

        // --- 4. Images, resources and external links ----------------------------------------
        add(new Image("logo", new PackageResourceReference(NavbarPanel.class, "logo.svg")));
        add(new ExternalLink("wicketSite", "https://wicket.apache.org", "wicket.apache.org"));

        // --- 5. Escaping --------------------------------------------------------------------
        add(new Label("escaped", "<script>alert('Gotcha!')</script> and <b>bold?</b>"));
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{ComponentsPage.class, Person.class};
    }
}
