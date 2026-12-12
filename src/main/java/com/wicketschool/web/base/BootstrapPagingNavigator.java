package com.wicketschool.web.base;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.ajax.markup.html.navigation.paging.AjaxPagingNavigation;
import org.apache.wicket.ajax.markup.html.navigation.paging.AjaxPagingNavigator;
import org.apache.wicket.markup.html.list.LoopItem;
import org.apache.wicket.markup.html.navigation.paging.IPageable;
import org.apache.wicket.markup.html.navigation.paging.IPagingLabelProvider;
import org.apache.wicket.markup.html.navigation.paging.PagingNavigation;

/**
 * Wicket's AJAX paging navigator with Bootstrap "pagination" markup
 * ({@code BootstrapPagingNavigator.html} replaces the default markup of the parent class).
 * The current page gets the {@code active} CSS class; disabled links lose their {@code href},
 * which {@code school.css} styles as disabled.
 */
public class BootstrapPagingNavigator extends AjaxPagingNavigator {

    public BootstrapPagingNavigator(String id, IPageable pageable) {
        super(id, pageable);
    }

    @Override
    protected PagingNavigation newNavigation(String id, IPageable pageable, IPagingLabelProvider labelProvider) {
        return new AjaxPagingNavigation(id, pageable, labelProvider) {
            @Override
            protected void populateItem(LoopItem item) {
                super.populateItem(item);
                if (getStartIndex() + item.getIndex() == pageable.getCurrentPage()) {
                    item.add(AttributeModifier.append("class", "active"));
                }
            }
        };
    }

    @Override
    protected void onConfigure() {
        super.onConfigure();
        setVisible(getPageable().getPageCount() > 1);
    }
}
