package com.wicketschool.web.lessons.i18n;

import com.wicketschool.web.AbstractWicketTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class LocalizationPageTest extends AbstractWicketTest {

    @BeforeEach
    void openPageInEnglish() {
        tester.getSession().setLocale(Locale.ENGLISH);
        tester.startPage(LocalizationPage.class);
        tester.assertRenderedPage(LocalizationPage.class);
    }

    @Test
    void englishTextsComeFromTheDefaultPropertiesFile() {
        tester.assertLabel("currentLocale", "en");
        tester.assertContains("This paragraph comes from LocalizationPage.properties");
        tester.assertLabel("fromJava", "Hello from getString() in Java!");
        tester.assertContains("placeholder=\"Search the glossary...\"");
    }

    @Test
    void messageFormatPicksThePluralForm() {
        tester.assertLabel("inbox0", "Hello Ada, you have no new messages.");
        tester.assertLabel("inbox1", "Hello Ada, you have one new message.");
        tester.assertLabel("inbox42", "Hello Ada, you have 42 new messages.");
    }

    @Test
    void numbersAreFormattedForTheLocale() {
        tester.assertLabel("number", "1,234,567.891");
    }

    @Test
    void switchingToGermanChangesTextsAndFormats() {
        tester.clickLink("locales:1:switch");

        assertThat(tester.getSession().getLocale()).isEqualTo(Locale.GERMAN);
        tester.assertLabel("currentLocale", "de");
        tester.assertContains("Dieser Absatz stammt aus LocalizationPage_de.utf8.properties");
        tester.assertLabel("fromJava", "Hallo aus getString() in Java!");
        tester.assertLabel("inbox1", "Hallo Ada, du hast eine neue Nachricht.");
        tester.assertLabel("number", "1.234.567,891");
        tester.assertContains("Ein übersetzter Platzhalter"); // read as UTF-8
    }

    @Test
    void missingGermanTextsFallBackToTheDefault() {
        tester.clickLink("locales:1:switch");

        tester.assertContains("This text exists only in the default file");
    }
}
