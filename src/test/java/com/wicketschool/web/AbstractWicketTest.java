package com.wicketschool.web;

import com.wicketschool.SchoolSpringTest;
import com.wicketschool.TestData;
import com.wicketschool.WicketApplication;
import org.apache.wicket.Component;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.Page;
import org.apache.wicket.core.util.lang.WicketObjects;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.feedback.IFeedbackMessageFilter;
import org.apache.wicket.util.tester.WicketTester;
import org.apache.wicket.util.visit.IVisit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Base class of all page tests.
 * <p>
 * The Spring context (with the test database) is created once by the Spring TestContext framework
 * and shared. Every test gets a brand-new {@link WicketTester} - a new application, a new session
 * and a simulated servlet environment - so tests never influence each other's UI state.
 */
@SchoolSpringTest
public abstract class AbstractWicketTest {

    @Autowired
    private ApplicationContext springContext;

    protected WicketTester tester;

    @BeforeEach
    void createTester() {
        tester = new WicketTester(new WicketApplication(springContext));
    }

    @AfterEach
    void destroyTester() {
        tester.destroy();
    }

    protected SchoolSession session() {
        return (SchoolSession) tester.getSession();
    }

    protected void signIn(String username, String password) {
        assertThat(session().signIn(username, password)).as("sign in as " + username).isTrue();
    }

    protected void signInAsStudent() {
        signIn(TestData.STUDENT, TestData.STUDENT_PASSWORD);
    }

    protected void signInAsAdmin() {
        signIn(TestData.ADMIN, TestData.ADMIN_PASSWORD);
    }

    /** All error messages of the last request, as text. */
    protected List<String> errorMessages() {
        return messages(message -> message.getLevel() >= FeedbackMessage.ERROR);
    }

    /** All success and info messages of the last request, as text. */
    protected List<String> successMessages() {
        return messages(message -> message.getLevel() == FeedbackMessage.SUCCESS
                || message.getLevel() == FeedbackMessage.INFO);
    }

    private List<String> messages(IFeedbackMessageFilter filter) {
        return tester.getFeedbackMessages(filter).stream()
                .map(FeedbackMessage::getMessage)
                .map(Serializable::toString)
                .toList();
    }

    /** Serializes the page like Wicket's page store does; fails if anything in it is not serializable. */
    protected static void assertSerializable(Page page) {
        assertThat(WicketObjects.cloneObject(page)).as("serialized copy of " + page.getClass().getSimpleName())
                .isNotNull();
    }

    /** Finds the first component of a type that matches a condition, anywhere in the given container. */
    protected static <T extends Component> Optional<T> find(MarkupContainer container, Class<T> type,
                                                           Predicate<T> condition) {
        T found = container.visitChildren(type, (T component, IVisit<T> visit) -> {
            if (condition.test(component)) {
                visit.stop(component);
            }
        });
        return Optional.ofNullable(found);
    }
}
