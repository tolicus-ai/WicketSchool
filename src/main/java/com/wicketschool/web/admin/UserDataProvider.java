package com.wicketschool.web.admin;

import com.wicketschool.domain.User;
import com.wicketschool.service.UserService;
import com.wicketschool.web.base.EntityModel;
import com.wicketschool.web.base.SortAdapter;
import org.apache.wicket.extensions.markup.html.repeater.data.sort.SortOrder;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.injection.Injector;
import org.apache.wicket.model.IModel;
import org.apache.wicket.spring.injection.annot.SpringBean;

import java.util.Iterator;

/**
 * Feeds the user table of the admin page, one page of rows at a time, sorted in the database.
 * <p>
 * A data provider is not a component, so {@code @SpringBean} fields are injected explicitly with
 * {@code Injector.get().inject(this)}.
 */
public class UserDataProvider extends SortableDataProvider<User, String> {

    @SpringBean
    private UserService userService;

    public UserDataProvider() {
        Injector.get().inject(this);
        setSort("username", SortOrder.ASCENDING);
    }

    @Override
    public Iterator<? extends User> iterator(long first, long count) {
        return userService.findPage(first, count, SortAdapter.toSort(getSort())).iterator();
    }

    @Override
    public long size() {
        return userService.count();
    }

    @Override
    public IModel<User> model(User user) {
        return new EntityModel<>(user, userService::getById);
    }
}
