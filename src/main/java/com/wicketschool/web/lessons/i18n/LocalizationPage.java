package com.wicketschool.web.lessons.i18n;

import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lesson 11: localization. Texts come from {@code LocalizationPage.properties} (English, the default)
 * and {@code LocalizationPage_de.utf8.properties} (German); Wicket picks the file matching the
 * session's locale.
 */
public class LocalizationPage extends LessonPage {

    static final List<Locale> LOCALES = List.of(Locale.ENGLISH, Locale.GERMAN);

    public LocalizationPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();

        // --- Switching the locale of the session ----------------------------------------------------
        add(new ListView<>("locales", LOCALES) {
            @Override
            protected void populateItem(ListItem<Locale> item) {
                Locale locale = item.getModelObject();
                Link<Void> link = new Link<>("switch") {
                    @Override
                    public void onClick() {
                        getSession().setLocale(locale);
                    }
                };
                link.add(new Label("language", locale.getDisplayLanguage(locale)));
                link.add(AttributeModifier.append("class",
                        () -> isCurrent(locale) ? "btn-primary" : "btn-outline-primary"));
                item.add(link);
            }
        });
        add(new Label("currentLocale", () -> getLocale().toString()));

        // --- Texts from Java ------------------------------------------------------------------------
        add(new Label("fromJava", () -> getString("greeting.java")));

        // StringResourceModel: ${...} is resolved against the model, {0} by MessageFormat
        IModel<Map<String, String>> visitor = Model.ofMap(Map.of("name", "Ada"));
        add(new Label("inbox0", new StringResourceModel("inbox", this, visitor).setParameters(0)));
        add(new Label("inbox1", new StringResourceModel("inbox", this, visitor).setParameters(1)));
        add(new Label("inbox42", new StringResourceModel("inbox", this, visitor).setParameters(42)));

        // --- Locale-aware conversion ----------------------------------------------------------------
        add(new Label("number", Model.of(1234567.891)));
        add(new Label("date", Model.of(LocalDate.of(2026, 12, 24))));
    }

    private boolean isCurrent(Locale locale) {
        return getLocale().getLanguage().equals(locale.getLanguage());
    }
}
