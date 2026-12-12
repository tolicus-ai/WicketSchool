package com.wicketschool.web.lessons.forms;

import com.wicketschool.domain.ContactTopic;
import com.wicketschool.domain.ExperienceLevel;
import com.wicketschool.service.ContactSubmission;

import java.io.Serializable;

/**
 * The form bean of the contact form: one property per form component. It belongs to the web
 * layer; {@link #toSubmission()} converts it into the immutable record the service expects.
 */
public class ContactForm implements Serializable {

    private String name;
    private String email;
    private ContactTopic topic;
    private ExperienceLevel experience = ExperienceLevel.BEGINNER;
    private Integer age;
    private String message;
    private boolean newsletter;
    private boolean acceptTerms;

    public ContactSubmission toSubmission() {
        return new ContactSubmission(name, email, topic, experience, age, message, newsletter);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ContactTopic getTopic() {
        return topic;
    }

    public void setTopic(ContactTopic topic) {
        this.topic = topic;
    }

    public ExperienceLevel getExperience() {
        return experience;
    }

    public void setExperience(ExperienceLevel experience) {
        this.experience = experience;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isNewsletter() {
        return newsletter;
    }

    public void setNewsletter(boolean newsletter) {
        this.newsletter = newsletter;
    }

    public boolean isAcceptTerms() {
        return acceptTerms;
    }

    public void setAcceptTerms(boolean acceptTerms) {
        this.acceptTerms = acceptTerms;
    }
}
