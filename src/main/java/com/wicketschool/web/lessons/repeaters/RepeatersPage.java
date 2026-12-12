package com.wicketschool.web.lessons.repeaters;

import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;
import com.wicketschool.service.GlossaryService;
import com.wicketschool.web.base.BootstrapDataTable;
import com.wicketschool.web.base.BootstrapPagingNavigator;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.AttributeModifier;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.PropertyColumn;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.repeater.Item;
import org.apache.wicket.markup.repeater.RepeatingView;
import org.apache.wicket.markup.repeater.data.DataView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;

import java.util.List;
import java.util.Map;

/**
 * Lesson 4: the repeaters - from the hand-made {@link RepeatingView} to a sortable, pageable
 * {@code DataTable} backed by the database.
 */
public class RepeatersPage extends LessonPage {

    private static final List<String> PRINCIPLES = List.of(
            "Just Java - and just HTML",
            "Components are reusable objects",
            "State is managed for you",
            "Secure by default");

    @SpringBean
    private GlossaryService glossaryService;

    public RepeatersPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(newRepeatingView("principles"));
        add(newCategoryList("categories"));
        add(newGlossaryCards("cardsContainer"));
        add(newGlossaryTable("table"));
    }

    /** RepeatingView: you create every child yourself, with ids from newChildId(). */
    private RepeatingView newRepeatingView(String id) {
        RepeatingView view = new RepeatingView(id);
        for (String principle : PRINCIPLES) {
            view.add(new Label(view.newChildId(), principle));
        }
        return view;
    }

    /** ListView: one item per element of a list - here the glossary categories with their counts. */
    private ListView<GlossaryCategory> newCategoryList(String id) {
        IModel<Map<GlossaryCategory, Long>> counts = LoadableDetachableModel.of(glossaryService::countByCategory);
        return new ListView<>(id, List.of(GlossaryCategory.values())) {
            @Override
            protected void populateItem(ListItem<GlossaryCategory> item) {
                GlossaryCategory category = item.getModelObject();
                item.add(new Label("index", item.getIndex() + 1));
                item.add(new Label("category", category.getLabel()));
                item.add(new Label("count", () -> counts.getObject().getOrDefault(category, 0L)));
                if (item.getIndex() % 2 == 1) {
                    item.add(AttributeModifier.append("class", "list-group-item-light"));
                }
            }

            @Override
            protected void onDetach() {
                counts.detach();
                super.onDetach();
            }
        };
    }

    /** DataView + IDataProvider + PagingNavigator: only the rows of the current page are loaded. */
    private WebMarkupContainer newGlossaryCards(String id) {
        WebMarkupContainer container = new WebMarkupContainer(id);
        container.setOutputMarkupId(true); // the AJAX pager re-renders this container

        DataView<GlossaryEntry> cards = new DataView<>("cards", new GlossaryDataProvider(), 6) {
            @Override
            protected void populateItem(Item<GlossaryEntry> item) {
                item.add(new Label("name", item.getModel().map(GlossaryEntry::getName)));
                item.add(new Label("category", item.getModel().map(entry -> entry.getCategory().getLabel())));
                item.add(new Label("description", item.getModel().map(GlossaryEntry::getDescription)));
            }
        };
        container.add(cards);
        container.add(new BootstrapPagingNavigator("pager", cards));
        return container;
    }

    /** DataTable: columns, sortable headers and paging in a few lines. */
    private BootstrapDataTable<GlossaryEntry, String> newGlossaryTable(String id) {
        List<IColumn<GlossaryEntry, String>> columns = List.of(
                new PropertyColumn<>(Model.of("Name"), "name", "name"),
                new LambdaColumn<>(Model.of("Category"), "category", entry -> entry.getCategory().getLabel()),
                new PropertyColumn<>(Model.of("Class"), "className", "className") {
                    @Override
                    public String getCssClass() {
                        return "small font-monospace text-break";
                    }
                });
        return new BootstrapDataTable<>(id, columns, new GlossaryDataProvider(), 8);
    }

    @Override
    protected Class<?>[] getSourceClasses() {
        return new Class<?>[]{RepeatersPage.class, GlossaryDataProvider.class};
    }
}
