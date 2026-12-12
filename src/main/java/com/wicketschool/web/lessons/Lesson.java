package com.wicketschool.web.lessons;

import com.wicketschool.web.lessons.ajax.AjaxPage;
import com.wicketschool.web.lessons.authentication.AuthenticationLessonPage;
import com.wicketschool.web.lessons.authorization.AuthorizationLessonPage;
import com.wicketschool.web.lessons.components.ComponentsPage;
import com.wicketschool.web.lessons.forms.FormsPage;
import com.wicketschool.web.lessons.i18n.LocalizationPage;
import com.wicketschool.web.lessons.layout.LayoutPage;
import com.wicketschool.web.lessons.navigation.NavigationPage;
import com.wicketschool.web.lessons.persistence.PersistenceLessonPage;
import com.wicketschool.web.lessons.repeaters.RepeatersPage;
import com.wicketschool.web.lessons.testing.TestingLessonPage;
import com.wicketschool.web.lessons.upload.FileUploadPage;
import org.apache.wicket.markup.html.WebPage;

import java.util.Arrays;
import java.util.Optional;

/**
 * The table of contents of the tutorial - a single place that knows every lesson, its order, its
 * URL and its page class. The home page, the navigation bar, the lesson sidebar, the
 * previous/next links and the URL mounting in {@code WicketApplication} are all driven by it.
 */
public enum Lesson {

    COMPONENTS("Components & Models",
            "Labels, links and images - and the models that feed them with data.",
            "bi-boxes", "/lessons/components", ComponentsPage.class, false),
    NAVIGATION("Pages & Navigation",
            "Bookmarkable pages, page parameters, mounted URLs and stateful links.",
            "bi-signpost-split", "/lessons/navigation", NavigationPage.class, false),
    LAYOUT("Layouts & Reusable Markup",
            "Markup inheritance, panels, fragments, borders and enclosures.",
            "bi-layout-text-window-reverse", "/lessons/layout", LayoutPage.class, false),
    REPEATERS("Repeaters & Data Tables",
            "RepeatingView, ListView, a paged DataView and a sortable DataTable on top of the database.",
            "bi-table", "/lessons/repeaters", RepeatersPage.class, false),
    FORMS("Forms & Validation",
            "Form components, converters, validators and feedback messages - the result is saved to SQLite.",
            "bi-ui-checks", "/lessons/forms", FormsPage.class, false),
    AJAX("AJAX & Dynamic Content",
            "Update parts of a page without reloading it: live search, dependent selects, timers and dialogs.",
            "bi-lightning-charge", "/lessons/ajax", AjaxPage.class, false),
    AUTHENTICATION("Authentication",
            "Sign in, sign out and registration with AuthenticatedWebSession.",
            "bi-person-lock", "/lessons/authentication", AuthenticationLessonPage.class, false),
    AUTHORIZATION("Authorization",
            "Protect pages and components with roles, annotations and authorization strategies.",
            "bi-shield-lock", "/lessons/authorization", AuthorizationLessonPage.class, false),
    FILE_UPLOAD("File Upload & Download",
            "Multipart forms, size limits, storing files safely and streaming them back. Members only!",
            "bi-cloud-arrow-up", "/lessons/files", FileUploadPage.class, true),
    PERSISTENCE("Dependency Injection & Persistence",
            "@SpringBean, transactional services, Hibernate entities and detachable models.",
            "bi-database", "/lessons/persistence", PersistenceLessonPage.class, false),
    LOCALIZATION("Localization",
            "Resource bundles, wicket:message, StringResourceModel and locale-aware number formatting.",
            "bi-translate", "/lessons/localization", LocalizationPage.class, false),
    TESTING("Testing",
            "Test pages and components with WicketTester and FormTester - no browser, no server.",
            "bi-check2-circle", "/lessons/testing", TestingLessonPage.class, false);

    private final String title;
    private final String summary;
    private final String icon;
    private final String path;
    private final Class<? extends WebPage> pageClass;
    private final boolean membersOnly;

    Lesson(String title, String summary, String icon, String path, Class<? extends WebPage> pageClass,
           boolean membersOnly) {
        this.title = title;
        this.summary = summary;
        this.icon = icon;
        this.path = path;
        this.pageClass = pageClass;
        this.membersOnly = membersOnly;
    }

    /** Finds the lesson rendered by the given page class (or one of its superclasses). */
    public static Lesson forPage(Class<?> pageClass) {
        for (Class<?> type = pageClass; type != null; type = type.getSuperclass()) {
            Class<?> candidate = type;
            Optional<Lesson> lesson = Arrays.stream(values()).filter(l -> l.pageClass == candidate).findFirst();
            if (lesson.isPresent()) {
                return lesson.get();
            }
        }
        throw new IllegalArgumentException(pageClass.getName() + " is not the page of any lesson");
    }

    public int getNumber() {
        return ordinal() + 1;
    }

    public Optional<Lesson> previous() {
        return ordinal() == 0 ? Optional.empty() : Optional.of(values()[ordinal() - 1]);
    }

    public Optional<Lesson> next() {
        return ordinal() == values().length - 1 ? Optional.empty() : Optional.of(values()[ordinal() + 1]);
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    /** A Bootstrap Icons CSS class, e.g. {@code bi-table}. */
    public String getIcon() {
        return icon;
    }

    public String getPath() {
        return path;
    }

    public Class<? extends WebPage> getPageClass() {
        return pageClass;
    }

    public boolean isMembersOnly() {
        return membersOnly;
    }
}
