package com.wicketschool.web.lessons.testing;

import com.wicketschool.web.lessons.Lesson;
import com.wicketschool.web.lessons.LessonPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.request.mapper.parameter.PageParameters;

/**
 * Lesson 12: testing Wicket applications. The page mostly explains; the real thing lives in
 * {@code src/test/java} - every page of this site, including this one, is covered by WicketTester tests.
 */
public class TestingLessonPage extends LessonPage {

    public TestingLessonPage(PageParameters parameters) {
        super(parameters);
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        add(new Label("lessonCount", Lesson.values().length));
    }
}
