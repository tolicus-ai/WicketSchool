package com.wicketschool.web.lessons;

import com.wicketschool.web.lessons.forms.FormsPage;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The table of contents must be consistent - every page, URL and number exactly once. */
class LessonTest {

    @Test
    void lessonsAreNumberedFromOne() {
        assertThat(Lesson.values()[0].getNumber()).isEqualTo(1);
        assertThat(Lesson.TESTING.getNumber()).isEqualTo(Lesson.values().length);
    }

    @Test
    void pathsAndPagesAreUnique() {
        assertThat(Arrays.stream(Lesson.values()).map(Lesson::getPath)).doesNotHaveDuplicates()
                .allMatch(path -> path.startsWith("/lessons/"));
        assertThat(Arrays.stream(Lesson.values()).map(Lesson::getPageClass)).doesNotHaveDuplicates();
    }

    @Test
    void everyLessonHasTextAndAnIcon() {
        assertThat(Lesson.values()).allSatisfy(lesson -> {
            assertThat(lesson.getTitle()).isNotBlank();
            assertThat(lesson.getSummary()).isNotBlank();
            assertThat(lesson.getIcon()).startsWith("bi-");
        });
    }

    @Test
    void previousAndNextFormAChain() {
        assertThat(Lesson.COMPONENTS.previous()).isEmpty();
        assertThat(Lesson.COMPONENTS.next()).contains(Lesson.NAVIGATION);
        assertThat(Lesson.NAVIGATION.previous()).contains(Lesson.COMPONENTS);
        assertThat(Lesson.TESTING.next()).isEmpty();
    }

    @Test
    void findsTheLessonOfAPageClassAndOfItsSubclasses() {
        assertThat(Lesson.forPage(FormsPage.class)).isEqualTo(Lesson.FORMS);
        assertThat(Lesson.forPage(SpecialFormsPage.class)).isEqualTo(Lesson.FORMS);
        assertThatThrownBy(() -> Lesson.forPage(String.class)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void onlyTheUploadLessonIsMembersOnly() {
        assertThat(Arrays.stream(Lesson.values()).filter(Lesson::isMembersOnly)).containsExactly(Lesson.FILE_UPLOAD);
    }

    /** A subclass that is never instantiated - only its class matters here. */
    private abstract static class SpecialFormsPage extends FormsPage {
        SpecialFormsPage() {
            super(null);
        }
    }
}
