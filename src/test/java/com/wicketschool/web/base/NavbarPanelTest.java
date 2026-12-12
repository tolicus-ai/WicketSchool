package com.wicketschool.web.base;

import com.wicketschool.web.AbstractWicketTest;
import com.wicketschool.web.HomePage;
import com.wicketschool.web.auth.LoginPage;
import com.wicketschool.web.lessons.Lesson;
import org.apache.wicket.markup.html.list.ListView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The navigation bar adapts to who is signed in. It is tested as part of the home page.
 * <p>
 * Note: a component whose RENDER action is not authorized counts as invisible for WicketTester,
 * so {@code assertInvisible} also covers the role check of the admin item.
 */
class NavbarPanelTest extends AbstractWicketTest {

    @Test
    void anonymousVisitorsSeeSignInAndRegister() {
        tester.startPage(HomePage.class);

        tester.assertVisible("navbar:anonymous");
        tester.assertInvisible("navbar:signedIn");
        tester.assertInvisible("navbar:memberItem");
        tester.assertInvisible("navbar:adminItem");

        tester.clickLink("navbar:anonymous:login");
        tester.assertRenderedPage(LoginPage.class);
    }

    @Test
    void membersSeeTheirNameButNoAdminLink() {
        signInAsStudent();
        tester.startPage(HomePage.class);

        tester.assertInvisible("navbar:anonymous");
        tester.assertVisible("navbar:signedIn");
        tester.assertVisible("navbar:memberItem");
        tester.assertLabel("navbar:signedIn:displayName", "Sam Student");
        tester.assertInvisible("navbar:adminItem");
    }

    @Test
    void administratorsAlsoSeeTheAdminLink() {
        signInAsAdmin();
        tester.startPage(HomePage.class);

        tester.assertVisible("navbar:adminItem");
        tester.assertLabel("navbar:signedIn:displayName", "Ada Admin");
    }

    @Test
    void listsAllLessons() {
        tester.startPage(HomePage.class);

        ListView<?> lessons = (ListView<?>) tester.getComponentFromLastRenderedPage("navbar:lessons");
        assertThat(lessons.getList()).hasSize(Lesson.values().length);
        tester.assertInvisible("navbar:lessons:0:link:lock");
        tester.assertVisible("navbar:lessons:" + Lesson.FILE_UPLOAD.ordinal() + ":link:lock");
    }
}
