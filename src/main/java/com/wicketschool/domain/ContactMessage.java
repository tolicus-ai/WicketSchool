package com.wicketschool.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A message sent through the contact form of lesson 5 (Forms &amp; Validation). */
@Entity
@Table(name = "contact_message")
public class ContactMessage extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String name;

    @Column(nullable = false, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ContactTopic topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExperienceLevel experience;

    private Integer age;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private boolean newsletter;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected ContactMessage() {
        // for JPA
    }

    public ContactMessage(String name, String email, ContactTopic topic, ExperienceLevel experience,
                          Integer age, String message, boolean newsletter) {
        this.name = name;
        this.email = email;
        this.topic = topic;
        this.experience = experience;
        this.age = age;
        this.message = message;
        this.newsletter = newsletter;
        this.createdAt = LocalDateTime.now();
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public ContactTopic getTopic() {
        return topic;
    }

    public ExperienceLevel getExperience() {
        return experience;
    }

    public Integer getAge() {
        return age;
    }

    public String getMessage() {
        return message;
    }

    public boolean isNewsletter() {
        return newsletter;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
