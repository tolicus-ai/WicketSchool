package com.wicketschool.web.lessons.persistence;

import com.wicketschool.TestData;
import com.wicketschool.service.StatisticsService;
import com.wicketschool.service.UserService;
import com.wicketschool.web.AbstractWicketTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class PersistenceLessonPageTest extends AbstractWicketTest {

    @Autowired
    private UserService userService;

    @BeforeEach
    void openPage() {
        tester.startPage(PersistenceLessonPage.class);
        tester.assertRenderedPage(PersistenceLessonPage.class);
    }

    @Test
    void showsLiveDatabaseStatistics() {
        tester.assertLabel("users", String.valueOf(userService.count()));
        tester.assertLabel("glossary", String.valueOf(TestData.GLOSSARY_SIZE));
    }

    @Test
    void injectedServiceIsAProxyNotTheBeanItself() {
        String proxyClass = tester.getComponentFromLastRenderedPage("proxyClass").getDefaultModelObjectAsString();

        assertThat(proxyClass).isNotEqualTo(StatisticsService.class.getName()).contains("StatisticsService");
    }

    @Test
    void detachableModelLoadsOncePerRequest() {
        tester.assertLabel("loadCount", "1");

        tester.clickLink("rerender");
        tester.assertLabel("loadCount", "2");

        tester.clickLink("rerender");
        tester.assertLabel("loadCount", "3");
    }
}
