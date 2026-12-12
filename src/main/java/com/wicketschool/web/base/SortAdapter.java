package com.wicketschool.web.base;

import com.wicketschool.repository.Sort;
import org.apache.wicket.extensions.markup.html.repeater.util.SortParam;

/** Translates Wicket's {@link SortParam} (UI) into the repository's {@link Sort} (back end). */
public final class SortAdapter {

    private SortAdapter() {
    }

    public static Sort toSort(SortParam<String> sortParam) {
        return sortParam == null ? null : new Sort(sortParam.getProperty(), sortParam.isAscending());
    }
}
