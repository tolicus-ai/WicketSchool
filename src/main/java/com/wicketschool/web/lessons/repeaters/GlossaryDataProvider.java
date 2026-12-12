package com.wicketschool.web.lessons.repeaters;

import com.wicketschool.domain.GlossaryEntry;
import com.wicketschool.service.GlossaryService;
import com.wicketschool.web.base.EntityModel;
import com.wicketschool.web.base.SortAdapter;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.SortOrder;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.injection.Injector;
import org.apache.wicket.model.IModel;
import org.apache.wicket.spring.injection.annot.SpringBean;

import java.util.Iterator;

/**
 * An {@link org.apache.wicket.markup.repeater.data.IDataProvider} answers three questions for a
 * pageable repeater:
 * <ol>
 *     <li>{@link #size()} - how many rows are there in total? (for the pager)</li>
 *     <li>{@link #iterator(long, long)} - give me rows {@code first} to {@code first + count}</li>
 *     <li>{@link #model(Object)} - wrap one row in a model (detachable: only the id is kept)</li>
 * </ol>
 * {@link SortableDataProvider} adds the current sort order, which clickable table headers change.
 */
public class GlossaryDataProvider extends SortableDataProvider<GlossaryEntry, String> {

    @SpringBean
    private GlossaryService glossaryService;

    public GlossaryDataProvider() {
        Injector.get().inject(this); // not a component: inject @SpringBean fields explicitly
        setSort("name", SortOrder.ASCENDING);
    }

    @Override
    public Iterator<? extends GlossaryEntry> iterator(long first, long count) {
        return glossaryService.findPage(null, null, first, count, SortAdapter.toSort(getSort())).iterator();
    }

    @Override
    public long size() {
        return glossaryService.count();
    }

    @Override
    public IModel<GlossaryEntry> model(GlossaryEntry entry) {
        return new EntityModel<>(entry, glossaryService::getById);
    }
}
