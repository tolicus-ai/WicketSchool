package com.wicketschool.service;

import com.wicketschool.SchoolSpringTest;
import com.wicketschool.TestData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@SchoolSpringTest
class StatisticsServiceTest {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private UserService userService;

    @Test
    void reportsTheCountsOfTheOtherServices() {
        SiteStatistics statistics = statisticsService.current();

        assertThat(statistics.users()).isEqualTo(userService.count()).isGreaterThanOrEqualTo(2);
        assertThat(statistics.glossaryEntries()).isEqualTo(TestData.GLOSSARY_SIZE);
        assertThat(statistics.uploadedFiles()).isNotNegative();
        assertThat(statistics.uploadedBytes()).isNotNegative();
        assertThat(statistics.contactMessages()).isNotNegative();
    }
}
