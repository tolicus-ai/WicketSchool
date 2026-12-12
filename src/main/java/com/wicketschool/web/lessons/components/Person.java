package com.wicketschool.web.lessons.components;

import java.io.Serializable;

/**
 * A plain Java bean used to demonstrate property models. It is {@link Serializable} because it
 * is stored in the page, and pages are serialized between requests.
 */
public class Person implements Serializable {

    private String name;
    private String email;
    private String city;

    public Person(String name, String email, String city) {
        this.name = name;
        this.email = email;
        this.city = city;
    }

    public static Person sample() {
        return new Person("Grace Hopper", "grace@example.com", "Arlington");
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

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
