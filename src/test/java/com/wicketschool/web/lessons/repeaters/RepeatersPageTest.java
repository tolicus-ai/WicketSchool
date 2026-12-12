package com.wicketschool.web.lessons.repeaters;

import com.wicketschool.TestData;
import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.domain.GlossaryEntry;
import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.SortOrder;
import org.apache.wicket.extensions.markup.html.repeater.data.table.DataTable;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.OrderByLink;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.repeater.RepeatingView;
import org.apache.wicket.markup.repeater.data.DataView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RepeatersPageTest extends AbstractWicketTest {

    @BeforeEach
    void openPage() {
        tester.startPage(RepeatersPage.class);
        tester.assertRenderedPage(RepeatersPage.class);
    }

    @Test
    void repeatingViewRendersEveryChild() {
        RepeatingView principles = (RepeatingView) tester.getComponentFromLastRenderedPage("principles");
        assertThat(principles.size()).isEqualTo(4);
        tester.assertContains("Secure by default");
    }

    @Test
    void listViewShowsEveryCategoryWithItsCount() {
        ListView<?> categories = (ListView<?>) tester.getComponentFromLastRenderedPage("categories");
        assertThat(categories.getList()).hasSize(GlossaryCategory.values().length);
        tester.assertLabel("categories:0:index", "1");
        tester.assertLabel("categories:0:category", "Core");
        tester.assertLabel("categories:7:count", "3"); // TESTING
    }

    @Test
    @SuppressWarnings("unchecked")
    void dataViewPagesThroughTheGlossaryWithAjax() {
        DataView<GlossaryEntry> cards = (DataView<GlossaryEntry>) tester.getComponentFromLastRenderedPage("cardsContainer:cards");
        assertThat(cards.getItemCount()).isEqualTo(TestData.GLOSSARY_SIZE);
        assertThat(cards.size()).isEqualTo(6);
        assertThat(cards.getCurrentPage()).isZero();

        tester.clickLink("cardsContainer:pager:next", true);

        assertThat(cards.getCurrentPage()).isEqualTo(1);
        tester.assertComponentOnAjaxResponse("cardsContainer");
    }

    @Test
    @SuppressWarnings("unchecked")
    void dataTableSortsWhenAHeaderIsClicked() {
        DataTable<GlossaryEntry, String> table = (DataTable<GlossaryEntry, String>) tester.getComponentFromLastRenderedPage("table");
        GlossaryDataProvider provider = (GlossaryDataProvider) table.getDataProvider();
        assertThat(table.getRowCount()).isEqualTo(TestData.GLOSSARY_SIZE);
        assertThat(table.getItemsPerPage()).isEqualTo(8);
        assertThat(provider.getSortState().getPropertySortOrder("name")).isEqualTo(SortOrder.ASCENDING);

        OrderByLink<?> nameHeader = find(table, OrderByLink.class, link -> true).orElseThrow();
        tester.clickLink(nameHeader.getPageRelativePath(), true);

        assertThat(provider.getSortState().getPropertySortOrder("name")).isEqualTo(SortOrder.DESCENDING);
        tester.assertComponentOnAjaxResponse("table");
    }
}
