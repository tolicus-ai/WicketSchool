package com.wicketschool.web.base;

import org.apache.wicket.extensions.ajax.markup.html.repeater.data.table.AjaxFallbackHeadersToolbar;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.ISortStateLocator;
import org.apache.wicket.extensions.markup.html.repeater.data.table.DataTable;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.NavigationToolbar;
import org.apache.wicket.extensions.markup.html.repeater.data.table.NoRecordsToolbar;
import org.apache.wicket.markup.html.navigation.paging.PagingNavigator;
import org.apache.wicket.markup.repeater.data.IDataProvider;

import java.util.List;

/**
 * A {@link DataTable} pre-configured the way most tables of this site need it:
 * AJAX-sortable headers on top, a Bootstrap pager at the bottom, and a row saying
 * "No Records Found" when the provider is empty.
 * <p>
 * Put it on a {@code <table>} tag and add Bootstrap classes there, e.g.
 * {@code <table wicket:id="table" class="table table-hover"></table>}.
 */
public class BootstrapDataTable<T, S> extends DataTable<T, S> {

    public <P extends IDataProvider<T> & ISortStateLocator<S>> BootstrapDataTable(
            String id, List<? extends IColumn<T, S>> columns, P dataProvider, long rowsPerPage) {
        super(id, columns, dataProvider, rowsPerPage);
        addTopToolbar(new AjaxFallbackHeadersToolbar<>(this, dataProvider));
        addBottomToolbar(new NavigationToolbar(this) {
            @Override
            protected PagingNavigator newPagingNavigator(String navigatorId, DataTable<?, ?> table) {
                return new BootstrapPagingNavigator(navigatorId, table);
            }
        });
        addBottomToolbar(new NoRecordsToolbar(this));
    }
}
