package com.wicketschool.web.lessons.ajax;

import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;
import com.wicketschool.service.GlossaryService;
import com.wicketschool.web.base.BootstrapFeedbackPanel;
import com.wicketschool.web.base.EntityModel;
import com.wicketschool.web.base.ValidationCssBehavior;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.AjaxSelfUpdatingTimerBehavior;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.ajax.attributes.ThrottlingSettings;
import org.apache.wicket.ajax.form.AjaxFormComponentUpdatingBehavior;
import org.apache.wicket.ajax.form.OnChangeAjaxBehavior;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.extensions.ajax.markup.html.AjaxLazyLoadPanel;
import org.apache.wicket.extensions.ajax.markup.html.modal.ModalDialog;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.ChoiceRenderer;
import org.apache.wicket.markup.html.form.DropDownChoice;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LambdaModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.apache.wicket.validation.validator.StringValidator;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Lesson 6: AJAX. Every demo follows the same recipe:
 * <ol>
 *     <li>the component to update gets {@code setOutputMarkupId(true)};</li>
 *     <li>an AJAX component or behavior changes some state on the server;</li>
 *     <li>{@code target.add(component)} sends the re-rendered component back to the browser.</li>
 * </ol>
 * No JavaScript is written by hand.
 */
public class AjaxPage extends LessonPage {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Duration LAZY_LOAD_DELAY = Duration.ofMillis(1500);

    @SpringBean
    private GlossaryService glossaryService;

    private int counter;
    private String query;
    private GlossaryCategory selectedCategory;
    private GlossaryOption selectedEntry;
    private boolean secretVisible;
    private String nickname;
    private final long createdAtMillis = System.currentTimeMillis();

    public AjaxPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        addCounter();
        addLiveSearch();
        addDependentSelects();
        addClock();
        addToggle();
        addAjaxForm();
        addModalDialog();
        addLazyPanel();
    }

    // --- 1. AjaxLink ------------------------------------------------------------------------------
    private void addCounter() {
        Label counterLabel = new Label("counter", () -> counter);
        counterLabel.setOutputMarkupId(true);
        add(counterLabel);
        add(new AjaxLink<Void>("increment") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                counter++;
                target.add(counterLabel);
            }
        });
        add(new AjaxLink<Void>("decrement") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                counter--;
                target.add(counterLabel);
            }
        });
    }

    // --- 2. Live search -------------------------------------------------------------------------
    private void addLiveSearch() {
        Form<Void> searchForm = new Form<>("searchForm");
        add(searchForm);

        IModel<List<GlossaryEntry>> matches = LoadableDetachableModel.of(() -> glossaryService.search(query, 8));
        WebMarkupContainer results = new WebMarkupContainer("results");
        results.setOutputMarkupId(true);
        results.add(new ListView<>("match", matches) {
            @Override
            protected void populateItem(ListItem<GlossaryEntry> item) {
                item.add(new Label("name", item.getModel().map(GlossaryEntry::getName)));
                item.add(new Label("category", item.getModel().map(entry -> entry.getCategory().getLabel())));
                item.add(new Label("description", item.getModel().map(GlossaryEntry::getDescription)));
            }
        });
        results.add(new WebMarkupContainer("noMatches") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(hasQuery() && matches.getObject().isEmpty());
            }
        });
        results.add(new WebMarkupContainer("hint") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(!hasQuery());
            }
        });
        searchForm.add(results);

        TextField<String> queryField = new TextField<>("query", LambdaModel.of(() -> query, value -> query = value));
        queryField.add(new OnChangeAjaxBehavior() {
            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                target.add(results);
            }

            @Override
            protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
                super.updateAjaxAttributes(attributes);
                // wait until the user pauses typing for 300 ms
                attributes.setThrottlingSettings(new ThrottlingSettings(Duration.ofMillis(300), true));
            }
        });
        searchForm.add(queryField);
    }

    private boolean hasQuery() {
        return query != null && !query.isBlank();
    }

    // --- 3. Dependent select boxes --------------------------------------------------------------
    private void addDependentSelects() {
        Form<Void> selectForm = new Form<>("selectForm");
        add(selectForm);

        DropDownChoice<GlossaryCategory> category = new DropDownChoice<>("category",
                LambdaModel.of(() -> selectedCategory, value -> selectedCategory = value),
                List.of(GlossaryCategory.values()),
                new ChoiceRenderer<>("label"));

        IModel<List<GlossaryOption>> options = LoadableDetachableModel.of(() ->
                glossaryService.findByCategory(selectedCategory).stream().map(GlossaryOption::of).toList());
        DropDownChoice<GlossaryOption> entry = new DropDownChoice<>("entry",
                LambdaModel.of(() -> selectedEntry, value -> selectedEntry = value),
                options, new GlossaryOptionRenderer()) {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setEnabled(selectedCategory != null);
            }
        };
        entry.setOutputMarkupId(true);

        IModel<GlossaryEntry> selected = LoadableDetachableModel.of(() ->
                selectedEntry == null ? null : glossaryService.findById(selectedEntry.id()).orElse(null));
        WebMarkupContainer details = new WebMarkupContainer("details") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(selected.getObject() != null);
            }

            @Override
            protected void onDetach() {
                selected.detach();
                super.onDetach();
            }
        };
        details.setOutputMarkupPlaceholderTag(true); // an invisible component still needs a tag to be updated
        details.add(new Label("detailName", selected.map(GlossaryEntry::getName)));
        details.add(new Label("detailClass", selected.map(GlossaryEntry::getClassName)));
        details.add(new Label("detailDescription", selected.map(GlossaryEntry::getDescription)));

        category.add(new AjaxFormComponentUpdatingBehavior("change") {
            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                selectedEntry = null;
                target.add(entry, details);
            }
        });
        entry.add(new AjaxFormComponentUpdatingBehavior("change") {
            @Override
            protected void onUpdate(AjaxRequestTarget target) {
                target.add(details);
            }
        });
        selectForm.add(category, entry, details);
    }

    // --- 4. Timer -------------------------------------------------------------------------------
    private void addClock() {
        Label clock = new Label("clock", () -> LocalTime.now().format(TIME));
        AjaxSelfUpdatingTimerBehavior timer = new AjaxSelfUpdatingTimerBehavior(Duration.ofSeconds(1));
        clock.add(timer);
        add(clock);

        AjaxLink<Void> toggleClock = new AjaxLink<>("toggleClock") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                if (timer.isStopped()) {
                    timer.restart(target);
                } else {
                    timer.stop(target);
                }
                target.add(this);
            }
        };
        toggleClock.setBody(() -> timer.isStopped() ? "Resume" : "Pause");
        toggleClock.setOutputMarkupId(true);
        add(toggleClock);
    }

    // --- 5. Show and hide -----------------------------------------------------------------------
    private void addToggle() {
        WebMarkupContainer secret = new WebMarkupContainer("secret") {
            @Override
            protected void onConfigure() {
                super.onConfigure();
                setVisible(secretVisible);
            }
        };
        secret.setOutputMarkupPlaceholderTag(true);
        add(secret);

        AjaxLink<Void> toggle = new AjaxLink<>("toggleSecret") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                secretVisible = !secretVisible;
                target.add(secret, this);
            }
        };
        toggle.setBody(() -> secretVisible ? "Hide the secret" : "Reveal the secret");
        toggle.setOutputMarkupId(true);
        add(toggle);
    }

    // --- 6. AJAX form submit --------------------------------------------------------------------
    private void addAjaxForm() {
        Form<Void> form = new Form<>("ajaxForm");
        form.setOutputMarkupId(true);
        add(form);

        TextField<String> nicknameField = new TextField<>("nickname", LambdaModel.of(() -> nickname, value -> nickname = value));
        nicknameField.setRequired(true).add(StringValidator.lengthBetween(3, 20));
        form.add(nicknameField);
        form.add(new BootstrapFeedbackPanel("ajaxFeedback", form));
        form.add(new AjaxButton("save") {
            @Override
            protected void onSubmit(AjaxRequestTarget target) {
                form.success(getString("ajax.greeting", Model.ofMap(Map.of("nickname", nickname))));
                target.add(form);
            }

            @Override
            protected void onError(AjaxRequestTarget target) {
                target.add(form); // shows the validation errors
            }
        });
        ValidationCssBehavior.addTo(form);
    }

    // --- 7. Modal dialog ------------------------------------------------------------------------
    private void addModalDialog() {
        ModalDialog dialog = new ModalDialog("dialog");
        dialog.add(AttributeModifier.append("class", "school-modal"));
        dialog.closeOnEscape();
        add(dialog);

        add(new AjaxLink<Void>("openDialog") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                glossaryService.random().ifPresent(entry -> dialog.open(
                        new GlossaryDetailPanel(ModalDialog.CONTENT_ID, new EntityModel<>(entry, glossaryService::getById)) {
                            @Override
                            protected void onClose(AjaxRequestTarget closeTarget) {
                                dialog.close(closeTarget);
                            }
                        }, target));
            }
        });
    }

    // --- 8. Lazy loading ------------------------------------------------------------------------
    private void addLazyPanel() {
        add(new AjaxLazyLoadPanel<>("lazy") {
            /** Polled by the panel's timer: no thread is blocked while we wait. */
            @Override
            protected boolean isContentReady() {
                return System.currentTimeMillis() - createdAtMillis >= LAZY_LOAD_DELAY.toMillis();
            }

            @Override
            public Component getLazyLoadComponent(String id) {
                long entries = glossaryService.count();
                int categories = glossaryService.countByCategory().size();
                return new Label(id, "Loaded at " + LocalTime.now().format(TIME) + ": the glossary contains "
                        + entries + " entries in " + categories + " categories.");
            }
        });
    }

    /** Renders a {@link GlossaryOption} as its name, identified by the entry id. */
    private static final class GlossaryOptionRenderer extends ChoiceRenderer<GlossaryOption> {

        @Override
        public Object getDisplayValue(GlossaryOption option) {
            return option.name();
        }

        @Override
        public String getIdValue(GlossaryOption option, int index) {
            return String.valueOf(option.id());
        }
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{AjaxPage.class, GlossaryDetailPanel.class, GlossaryOption.class};
    }
}
