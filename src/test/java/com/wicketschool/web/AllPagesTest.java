package com.wicketschool.web;

import com.wicketschool.web.admin.AdminPage;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.auth.LogoutPage;
import com.wicketschool.web.auth.RegisterPage;
import com.wicketschool.web.error.AccessDeniedPage;
import com.wicketschool.web.error.InternalErrorPage;
import com.wicketschool.web.error.NotFoundPage;
import com.wicketschool.web.error.PageExpiredPage;
import com.wicketschool.web.lessons.Lesson;
import com.wicketschool.web.lessons.LessonPage;
import com.wicketschool.web.lessons.navigation.GreetingPage;
import com.wicketschool.web.member.MemberDashboardPage;
import org.apache.wicket.Page;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke tests over the whole site: every page renders, has a mounted URL, and can be serialized
 * the way Wicket stores pages between requests.
 */
class AllPagesTest extends AbstractWicketTest {

    static Stream<Class<? extends WebPage>> publicPages() {
        Stream<Class<? extends WebPage>> lessons = Arrays.stream(Lesson.values())
                .filter(lesson -> !lesson.isMembersOnly())
                .map(Lesson::getPageClass);
        return Stream.concat(lessons, Stream.of(HomePage.class, LoginPage.class, RegisterPage.class,
                LogoutPage.class, AccessDeniedPage.class, NotFoundPage.class, InternalErrorPage.class,
                PageExpiredPage.class));
    }

    @ParameterizedTest
    @MethodSource("publicPages")
    void publicPagesRenderForAnonymousVisitorsAndAreSerializable(Class<? extends WebPage> pageClass) {
        Page page = tester.startPage(pageClass);

        tester.assertRenderedPage(pageClass);
        assertSerializable(page);
    }

    @ParameterizedTest
    @ValueSource(classes = {MemberDashboardPage.class, AdminPage.class})
    void privatePagesRenderForAdministratorsAndAreSerializable(Class<? extends WebPage> pageClass) {
        signInAsAdmin();
        Page page = tester.startPage(pageClass);

        tester.assertRenderedPage(pageClass);
        assertSerializable(page);
    }

    @ParameterizedTest
    @EnumSource(Lesson.class)
    void everyLessonIsReachableThroughItsMountedUrl(Lesson lesson) {
        signInAsStudent(); // the upload lesson needs a member
        tester.executeUrl(lesson.getPath().substring(1));

        tester.assertRenderedPage(lesson.getPageClass());
        assertThat(((LessonPage) tester.getLastRenderedPage()).getLesson()).isEqualTo(lesson);
        assertSerializable(tester.getLastRenderedPage());
    }

    @ParameterizedTest
    @EnumSource(Lesson.class)
    void wicketGeneratesTheMountedUrlForEveryLesson(Lesson lesson) {
        String url = tester.getRequestCycle().mapUrlFor(lesson.getPageClass(), new PageParameters()).toString();

        assertThat("/" + url).isEqualTo(lesson.getPath());
    }

    @Test
    void lessonPagesShowTheirOwnSourceCode() {
        tester.startPage(Lesson.FORMS.getPageClass());

        tester.assertContains("FormsPage.java");
        tester.assertContains("FormsPage.html");
        tester.assertContains("FormsPage.properties");
        tester.assertContains("public class FormsPage extends LessonPage");
    }

    @Test
    void lessonPagesLinkToTheirNeighbours() {
        tester.startPage(Lesson.NAVIGATION.getPageClass());

        tester.assertModelValue("previous:title", Lesson.COMPONENTS.getTitle());
        tester.assertModelValue("next:title", Lesson.LAYOUT.getTitle());
        tester.clickLink("next");
        tester.assertRenderedPage(Lesson.LAYOUT.getPageClass());
    }

    @Test
    void firstAndLastLessonHaveOnlyOneNeighbour() {
        tester.startPage(Lesson.COMPONENTS.getPageClass());
        tester.assertInvisible("previous");
        tester.assertVisible("next");

        tester.startPage(Lesson.TESTING.getPageClass());
        tester.assertVisible("previous");
        tester.assertInvisible("next");
    }

    @Test
    void greetingPageIsMountedWithAPathParameter() {
        tester.executeUrl("lessons/greeting/Ada?mood=happy");

        tester.assertRenderedPage(GreetingPage.class);
        tester.assertLabel("name", "Ada");
        tester.assertLabel("mood", "happy");
    }
}
