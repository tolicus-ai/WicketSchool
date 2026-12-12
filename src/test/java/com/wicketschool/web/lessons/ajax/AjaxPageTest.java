package com.wicketschool.web.lessons.ajax;

import com.wicketschool.domain.GlossaryCategory;
import com.wicketschool.web.AbstractWicketTest;
import org.apache.wicket.extensions.ajax.markup.html.AjaxLazyLoadPanel;
import org.apache.wicket.extensions.ajax.markup.html.modal.ModalDialog;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.util.tester.FormTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AjaxPageTest extends AbstractWicketTest {

    @BeforeEach
    void openPage() {
        tester.startPage(AjaxPage.class);
        tester.assertRenderedPage(AjaxPage.class);
    }

    @Test
    void ajaxLinkUpdatesOnlyTheCounter() {
        tester.clickLink("increment", true);
        tester.clickLink("increment", true);

        tester.assertComponentOnAjaxResponse("counter");
        tester.assertLabel("counter", "2");

        tester.clickLink("decrement", true);
        tester.assertLabel("counter", "1");
    }

    @Test
    void liveSearchShowsMatchingEntries() {
        tester.assertVisible("searchForm:results:hint");

        FormTester form = tester.newFormTester("searchForm");
        form.setValue("query", "lazy");
        tester.executeAjaxEvent("searchForm:query", "change");

        tester.assertComponentOnAjaxResponse("searchForm:results");
        ListView<?> matches = (ListView<?>) tester.getComponentFromLastRenderedPage("searchForm:results:match");
        assertThat(matches.getList()).isNotEmpty();
        tester.assertLabel("searchForm:results:match:0:name", "AjaxLazyLoadPanel");
        tester.assertInvisible("searchForm:results:hint");
    }

    @Test
    void liveSearchSaysSoWhenNothingMatches() {
        FormTester form = tester.newFormTester("searchForm");
        form.setValue("query", "xyzzy");
        tester.executeAjaxEvent("searchForm:query", "change");

        tester.assertVisible("searchForm:results:noMatches");
    }

    @Test
    void choosingACategoryFillsTheSecondSelect() {
        tester.assertDisabled("selectForm:entry");
        tester.assertInvisible("selectForm:details");

        FormTester form = tester.newFormTester("selectForm");
        form.select("category", GlossaryCategory.TESTING.ordinal());
        tester.executeAjaxEvent("selectForm:category", "change");

        tester.assertComponentOnAjaxResponse("selectForm:entry");
        tester.assertEnabled("selectForm:entry");

        form = tester.newFormTester("selectForm");
        form.select("entry", 0); // entries are sorted by name: FormTester, TagTester, WicketTester
        tester.executeAjaxEvent("selectForm:entry", "change");

        tester.assertComponentOnAjaxResponse("selectForm:details");
        tester.assertVisible("selectForm:details");
        tester.assertLabel("selectForm:details:detailName", "FormTester");
    }

    @Test
    void clockCanBePausedAndResumed() {
        tester.assertContains("Pause");

        tester.clickLink("toggleClock", true);
        tester.assertComponentOnAjaxResponse("toggleClock");
        tester.assertContains("Resume");

        tester.clickLink("toggleClock", true);
        tester.assertContains("Pause");
    }

    @Test
    void hiddenComponentIsRevealedWithAPlaceholderTag() {
        tester.assertInvisible("secret");
        tester.assertContains("data-wicket-placeholder");

        tester.clickLink("toggleSecret", true);

        tester.assertVisible("secret");
        tester.assertComponentOnAjaxResponse("secret");
    }

    @Test
    void ajaxFormShowsValidationErrorsWithoutReloading() {
        FormTester form = tester.newFormTester("ajaxForm");
        form.setValue("nickname", "ab");
        tester.executeAjaxEvent("ajaxForm:save", "click");

        tester.assertComponentOnAjaxResponse("ajaxForm");
        assertThat(errorMessages()).hasSize(1);

        form = tester.newFormTester("ajaxForm");
        form.setValue("nickname", "wicketeer");
        tester.executeAjaxEvent("ajaxForm:save", "click");

        tester.assertNoErrorMessage();
        assertThat(successMessages()).singleElement().asString().startsWith("Nice to meet you, wicketeer!");
    }

    @Test
    void modalDialogOpensWithARandomEntryAndCloses() {
        ModalDialog dialog = (ModalDialog) tester.getComponentFromLastRenderedPage("dialog");
        assertThat(dialog.isOpen()).isFalse();

        tester.clickLink("openDialog", true);

        assertThat(dialog.isOpen()).isTrue();
        tester.assertComponent("dialog:overlay:dialog:content", GlossaryDetailPanel.class);
        assertSerializable(tester.getLastRenderedPage());

        tester.clickLink("dialog:overlay:dialog:content:close", true);
        assertThat(dialog.isOpen()).isFalse();
    }

    @Test
    void lazyPanelStartsWithALoadingIndicator() {
        AjaxLazyLoadPanel<?> lazy = (AjaxLazyLoadPanel<?>) tester.getComponentFromLastRenderedPage("lazy");

        assertThat(lazy.isLoaded()).isFalse();
    }

    @Test
    void pageStaysSerializableAfterAjaxInteractions() {
        tester.clickLink("increment", true);
        FormTester form = tester.newFormTester("selectForm");
        form.select("category", GlossaryCategory.AJAX.ordinal());
        tester.executeAjaxEvent("selectForm:category", "change");

        assertSerializable(tester.getLastRenderedPage());
    }
}
